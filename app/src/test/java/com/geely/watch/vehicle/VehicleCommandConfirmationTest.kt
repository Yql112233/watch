package com.geely.watch.vehicle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VehicleCommandConfirmationTest {
    @Test
    fun onlyReadOnlyStatusQuerySkipsConfirmation() {
        VehicleCommand.values().forEach { command ->
            assertEquals(
                "Unexpected confirmation policy for $command",
                command != VehicleCommand.QUERY_STATUS,
                VehicleCommandConfirmation.requiresConfirmation(command)
            )
        }
    }

    @Test
    fun everyCommandHasAVisibleName() {
        VehicleCommand.values().forEach { command ->
            assertTrue(
                "Missing display name for $command",
                VehicleCommandConfirmation.displayName(command).isNotBlank()
            )
        }
    }

    @Test
    fun higherRiskCommandsHaveWarnings() {
        listOf(
            VehicleCommand.UNLOCK,
            VehicleCommand.REMOTE_START,
            VehicleCommand.WINDOWS_OPEN,
            VehicleCommand.WINDOWS_VENT,
            VehicleCommand.TRUNK_OPEN
        ).forEach { command ->
            assertTrue(
                "Expected a safety warning for $command",
                VehicleCommandConfirmation.warning(command).isNotBlank()
            )
        }
    }

    @Test
    fun ordinaryCommandsDoNotShowUnnecessaryWarning() {
        assertTrue(VehicleCommandConfirmation.warning(VehicleCommand.LOCK).isBlank())
        assertTrue(VehicleCommandConfirmation.warning(VehicleCommand.FIND_VEHICLE).isBlank())
        assertNotEquals("", VehicleCommandConfirmation.displayName(VehicleCommand.QUERY_STATUS))
        assertFalse(VehicleCommandConfirmation.requiresConfirmation(VehicleCommand.QUERY_STATUS))
    }
}
