// What the Kotlin compiler's box tests of context parameters found: `context(a, b) { }` and `contextOf<T>()` (files of
// the standard library ktc2 did not compile); two references to a property that bind equal values (a receiver, context
// arguments) not equal; a `fun interface` whose method takes a context parameter, made of a function value, called it
// without that argument; and two references bound to equal values of a value class not equal.

package ktc2test.regressions.contextparameters

class Logger(val prefix: String) {
	fun log(text: String): String = "$prefix$text"
}

context(logger: Logger)
fun greet(name: String): String = logger.log("hello $name")

context(logger: Logger)
fun current(): Logger = contextOf<Logger>()

context(tag: String, count: Int)
val label: String get() = tag + count

class Item(val name: String) {
	context(suffix: String)
	val decorated: String get() = name + suffix
}

fun interface Renderer {
	context(logger: Logger)
	fun render(): String
}

val rendering: context(Logger) () -> String get() = { contextOf<Logger>().log("rendered") }

val renderer = Renderer(rendering)

value class Point(val x: Int, val y: Int)

fun Point.shifted(delta: Int): String = "${x + delta}:${y + delta}"

fun main() {
	context(Logger("> ")) {
		println(greet("world"))
		println(current().prefix)
		println(renderer.render())
	}

	val vFirst = context("A", 1) { ::label }
	val vOther = context("B", 2) { ::label }
	val vSame = context("A", 1) { ::label }
	println("${vFirst.get()} ${vOther.get()} ${vFirst == vOther} ${vFirst == vSame} ${vFirst.hashCode() == vSame.hashCode()}")

	val vItem = Item("t")
	val vX = context("X") { vItem::decorated }
	val vY = context("Y") { vItem::decorated }
	val vX2 = context("X") { vItem::decorated }
	println("${vX.get()} ${vX == vY} ${vX == vX2} ${vX.hashCode() == vX2.hashCode()}")

	val vShift = Point(1, 2)::shifted
	val vShiftAgain = Point(1, 2)::shifted
	val vShiftOther = Point(1, 3)::shifted
	println("${vShift(10)} ${vShift == vShiftAgain} ${vShift.hashCode() == vShiftAgain.hashCode()} ${vShift == vShiftOther}")
}
