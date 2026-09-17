package com.blockninja.valkyrien_engineers.ships.modules

@Target(AnnotationTarget.PROPERTY)
annotation class VisibleInControlPanel(val min: Double = 0.0, val max: Double = 10.0)