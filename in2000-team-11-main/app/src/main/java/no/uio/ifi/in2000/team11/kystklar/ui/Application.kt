package no.uio.ifi.in2000.team11.kystklar.ui

import android.app.Application
import no.uio.ifi.in2000.team11.kystklar.data.NetworkModule

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
        NetworkModule.getInstance(applicationContext)
    }

    companion object {
        lateinit var instance: MyApplication
        private set
    }
}