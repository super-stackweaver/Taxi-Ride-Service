package com.cloudpay.taxi

fun main() {
    val testClass = RideServiceTest()
    val tests = listOf(
        "creating a ride stores RideCreated event and starts as pending" to testClass::`creating a ride stores RideCreated event and starts as pending`,
        "ride can move through the happy path lifecycle using events as source of truth" to testClass::`ride can move through the happy path lifecycle using events as source of truth`,
        "invalid lifecycle transition fails with meaningful error and does not append event" to testClass::`invalid lifecycle transition fails with meaningful error and does not append event`,
        "ride can be canceled before driving but not once passenger is in the car" to testClass::`ride can be canceled before driving but not once passenger is in the car`,
        "status can be reconstructed at a point in time by replaying events up to that timestamp" to testClass::`status can be reconstructed at a point in time by replaying events up to that timestamp`,
        "unknown ride and timestamp before creation return explicit not found errors" to testClass::`unknown ride and timestamp before creation return explicit not found errors`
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
