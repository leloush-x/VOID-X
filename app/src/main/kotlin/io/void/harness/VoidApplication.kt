package io.void.harness

import android.app.Application

class VoidApplication : Application() {
  internal lateinit var graph: AppGraph
    private set

  override fun onCreate() {
    super.onCreate()
    AppStrings.init(this)
    graph = AppGraph(this)
  }
}
