// What the Kotlin compiler's box tests of assert found: with assertions off (no `-ea`), `assert(...)` evaluated its
// condition, where Kotlin/Native and the JVM evaluate nothing of the call, its arguments included (a bound receiver of
// a function reference given as the message too).

package ktc2test.regressions.assertarguments

import kotlin.test.Test

var gCalls = ""

fun condition(inResult: Boolean): Boolean {
	gCalls += "condition "
	return inResult
}

fun List<Int>.describe(): String {
	gCalls += "describe "
	return "elements $this"
}

@Test
fun main() {
	assert(condition(true))
	assert(condition(false))
	assert(condition(false)) { gCalls += "message "; "failed" }
	val vList = listOf(1, 2)
	assert(vList.all { gCalls += "all "; it > 0 }, vList.filter { gCalls += "filter "; it > 1 }::describe)
	println("calls: [$gCalls]")
}
