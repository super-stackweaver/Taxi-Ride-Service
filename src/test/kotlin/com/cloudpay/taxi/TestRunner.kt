package com.cloudpay.taxi

fun main() {
    val testClass = RideServiceTest()
    val tests = listOf(
        "creating a ride stores RideCreated event and starts as pending" to testClass::`creating a ride stores RideCreated event and starts as pending`,
        "ride can move through the happy path lifecycle using events as source of truth" to testClass::`ride can move through the happy path lifecycle using events as source of truth`
    )

    var passed = 0
    tests.forEach { (name, test) ->
        try {
            test.invoke()
            println("PASS - $name")
            passed += 1
        } catch (throwable: Throwable) {
            println("FAIL - $name")
            throwable.printStackTrace()
            throw throwable
        }
    }

    println("$passed/${tests.size} tests passed")
}
