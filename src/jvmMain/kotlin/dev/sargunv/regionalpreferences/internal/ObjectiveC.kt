package dev.sargunv.regionalpreferences.internal

import java.lang.foreign.Arena
import java.lang.foreign.FunctionDescriptor
import java.lang.foreign.Linker
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout
import java.lang.invoke.MethodHandle
import java.util.concurrent.ConcurrentHashMap

/**
 * Minimal Objective-C runtime bridge built directly on JDK 25's `java.lang.foreign` API.
 *
 * Calls each selector's resolved implementation (`IMP`) directly rather than `objc_msgSend`, which
 * avoids variadic ABI differences across architectures.
 */
internal object ObjectiveC {
  private val linker = Linker.nativeLinker()

  private val libobjc by lazy {
    SymbolLookup.libraryLookup("/usr/lib/libobjc.A.dylib", Arena.global())
  }

  private val foundationLoaded by lazy {
    SymbolLookup.libraryLookup(
      "/System/Library/Frameworks/Foundation.framework/Foundation",
      Arena.global(),
    )
    true
  }

  private val objcGetClass: MethodHandle by lazy {
    downcall(
      libobjc,
      "objc_getClass",
      FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.ADDRESS),
    )
  }

  private val selRegisterName: MethodHandle by lazy {
    downcall(
      libobjc,
      "sel_registerName",
      FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.ADDRESS),
    )
  }

  private val objectGetClass: MethodHandle by lazy {
    downcall(
      libobjc,
      "object_getClass",
      FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.ADDRESS),
    )
  }

  private val classRespondsToSelector: MethodHandle by lazy {
    downcall(
      libobjc,
      "class_respondsToSelector",
      FunctionDescriptor.of(ValueLayout.JAVA_BYTE, ValueLayout.ADDRESS, ValueLayout.ADDRESS),
    )
  }

  private val classGetMethodImplementation: MethodHandle by lazy {
    downcall(
      libobjc,
      "class_getMethodImplementation",
      FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.ADDRESS),
    )
  }

  private val classes = ConcurrentHashMap<String, MemorySegment>()
  private val selectors = ConcurrentHashMap<String, MemorySegment>()

  fun <T> runInAutoreleasePool(block: () -> T): T {
    val pool = sendPointer(sendClassPointer("NSAutoreleasePool", "alloc"), "init")
    try {
      return block()
    } finally {
      if (pool != MemorySegment.NULL) {
        sendVoid(pool, "drain")
      }
    }
  }

  fun sendClassPointer(className: String, selectorName: String): MemorySegment =
    sendPointer(cls(className), selectorName)

  fun sendClassPointer(
    className: String,
    selectorName: String,
    arg1: MemorySegment,
    arg2: Long,
    arg3: MemorySegment,
  ): MemorySegment = sendPointer(cls(className), selectorName, arg1, arg2, arg3)

  fun sendPointer(receiver: MemorySegment, selectorName: String): MemorySegment {
    val sel = selector(selectorName)
    val imp = implementation(receiver, sel, selectorName)
    val handle =
      linker.downcallHandle(
        imp,
        FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.ADDRESS),
      )
    return handle.invokeWithArguments(receiver, sel) as MemorySegment
  }

  fun sendPointer(
    receiver: MemorySegment,
    selectorName: String,
    argument: MemorySegment,
  ): MemorySegment {
    val sel = selector(selectorName)
    val imp = implementation(receiver, sel, selectorName)
    val handle =
      linker.downcallHandle(
        imp,
        FunctionDescriptor.of(
          ValueLayout.ADDRESS,
          ValueLayout.ADDRESS,
          ValueLayout.ADDRESS,
          ValueLayout.ADDRESS,
        ),
      )
    return handle.invokeWithArguments(receiver, sel, argument) as MemorySegment
  }

  fun sendPointer(
    receiver: MemorySegment,
    selectorName: String,
    arg1: MemorySegment,
    arg2: Long,
    arg3: MemorySegment,
  ): MemorySegment {
    val sel = selector(selectorName)
    val imp = implementation(receiver, sel, selectorName)
    val handle =
      linker.downcallHandle(
        imp,
        FunctionDescriptor.of(
          ValueLayout.ADDRESS,
          ValueLayout.ADDRESS,
          ValueLayout.ADDRESS,
          ValueLayout.ADDRESS,
          ValueLayout.JAVA_LONG,
          ValueLayout.ADDRESS,
        ),
      )
    return handle.invokeWithArguments(receiver, sel, arg1, arg2, arg3) as MemorySegment
  }

  fun sendLong(receiver: MemorySegment, selectorName: String): Long {
    val sel = selector(selectorName)
    val imp = implementation(receiver, sel, selectorName)
    val handle =
      linker.downcallHandle(
        imp,
        FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.ADDRESS, ValueLayout.ADDRESS),
      )
    return handle.invokeWithArguments(receiver, sel) as Long
  }

  fun sendVoid(receiver: MemorySegment, selectorName: String) {
    val sel = selector(selectorName)
    val imp = implementation(receiver, sel, selectorName)
    val handle =
      linker.downcallHandle(
        imp,
        FunctionDescriptor.ofVoid(ValueLayout.ADDRESS, ValueLayout.ADDRESS),
      )
    handle.invokeWithArguments(receiver, sel)
  }

  fun nsString(value: String): MemorySegment =
    Arena.ofConfined().use { arena ->
      sendPointer(cls("NSString"), "stringWithUTF8String:", arena.allocateFrom(value))
    }

  fun utf8String(nsString: MemorySegment): String? {
    if (nsString == MemorySegment.NULL) return null
    val utf8 = sendPointer(nsString, "UTF8String")
    if (utf8 == MemorySegment.NULL) return null
    return utf8.reinterpret(Long.MAX_VALUE).getString(0)
  }

  private fun cls(name: String): MemorySegment =
    classes.computeIfAbsent(name) {
      check(foundationLoaded)
      val clazz =
        Arena.ofConfined().use { arena ->
          objcGetClass.invokeWithArguments(arena.allocateFrom(name)) as MemorySegment
        }
      check(clazz != MemorySegment.NULL) { "Objective-C class not found: $name" }
      clazz
    }

  private fun selector(name: String): MemorySegment =
    selectors.computeIfAbsent(name) {
      Arena.ofConfined().use { arena ->
        selRegisterName.invokeWithArguments(arena.allocateFrom(name)) as MemorySegment
      }
    }

  private fun implementation(
    receiver: MemorySegment,
    selector: MemorySegment,
    selectorName: String,
  ): MemorySegment {
    check(receiver != MemorySegment.NULL) { "Objective-C receiver is null for '$selectorName'" }
    val objClass = objectGetClass.invokeWithArguments(receiver) as MemorySegment
    check(objClass != MemorySegment.NULL) { "Objective-C object_getClass returned null" }
    val responds =
      (classRespondsToSelector.invokeWithArguments(objClass, selector) as Byte) != 0.toByte()
    check(responds) { "Objective-C receiver does not respond to '$selectorName'" }
    val imp = classGetMethodImplementation.invokeWithArguments(objClass, selector) as MemorySegment
    check(imp != MemorySegment.NULL) { "Objective-C IMP not found for '$selectorName'" }
    return imp
  }

  private fun downcall(
    lookup: SymbolLookup,
    symbol: String,
    descriptor: FunctionDescriptor,
  ): MethodHandle = linker.downcallHandle(lookup.findOrThrow(symbol), descriptor)
}
