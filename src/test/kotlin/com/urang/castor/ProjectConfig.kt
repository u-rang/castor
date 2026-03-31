package com.urang.castor

import io.kotest.core.config.AbstractProjectConfig
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.SpecExecutionMode
import io.kotest.core.spec.SpecExecutionOrder

object ProjectConfig : AbstractProjectConfig() {
    // Set default isolation mode
    // Optimization: Use InstancePerRoot to avoid re-executing for every leaf (Then)
    // while maintaining isolation between scenarios (Given).
    override val isolationMode = IsolationMode.InstancePerRoot

    // Spec execution order
    override val specExecutionOrder = SpecExecutionOrder.Undefined

    // Enable concurrent spec execution to speed up tests
    override val specExecutionMode = SpecExecutionMode.Concurrent
}
