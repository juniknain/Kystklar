package no.uio.ifi.in2000.team11.kystklar.data.setting

import androidx.datastore.core.Serializer
import kystklar.datastore.SettingsProto
import java.io.InputStream
import java.io.OutputStream

object SettingSerializer : Serializer<SettingsProto.Settings> {
    override val defaultValue: SettingsProto.Settings = SettingsProto.Settings.newBuilder()
        .setWindMin(0f)
        .setWindMax(20f)
        .setPrecipitationMin(0f)
        .setPrecipitationMax(20f)
        .setWaveHeightMin(0f)
        .setWaveHeightMax(5f)
        .setOceanCurrentMin(0f)
        .setOceanCurrentMax(20f)
        .build()

    override suspend fun readFrom(input: InputStream): SettingsProto.Settings {
        return SettingsProto.Settings.parseFrom(input)
    }

    override suspend fun writeTo(t: SettingsProto.Settings, output: OutputStream) {
        t.writeTo(output)
    }
}