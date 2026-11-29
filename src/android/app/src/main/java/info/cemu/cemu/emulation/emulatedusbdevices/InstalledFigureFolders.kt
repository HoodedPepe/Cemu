package info.cemu.cemu.emulation.emulatedusbdevices

import info.cemu.cemu.nativeinterface.NativeEmulatedUSBDevices

private val figureRelativePathRegex = Regex("emulatedUSBDevices/[^/]+/(.*)")

/** Unterordner der Figur relativ zum Figuren-Ordner, z. B. ["Spyro", "Giants"]. */
val NativeEmulatedUSBDevices.InstalledFigure.folders: List<String>
    get() {
        val relative = figureRelativePathRegex
            .find(path.replace('\\', '/'))
            ?.groupValues?.get(1)
            ?: return emptyList()
        return relative.split('/').dropLast(1)
    }