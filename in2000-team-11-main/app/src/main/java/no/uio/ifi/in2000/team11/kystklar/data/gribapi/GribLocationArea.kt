package no.uio.ifi.in2000.team11.kystklar.data.gribapi

    // Custom Point class to replace MapBox dependency
    data class Point(val longitude: Double, val latitude: Double) {
        companion object {
            fun fromLngLat(lng: Double, lat: Double): Point = Point(lng, lat)
        }
    }

    enum class GribLocationArea(
        val point: List<Point> = listOf()
    ) {

        // I searched through the data for the lowest and highest points of each value,
        // and plotted the centers based on these.
        // God may judge me, but his sins largely outweigh my own.
        OSLOFJORD(
            point = listOf<Point>(
                Point.fromLngLat(
                    (9.80000019073486 + 10.6999998092651) / 2,
                    (58.9000015258789 + 59.9000015258789) / 2
                ),
                Point.fromLngLat(10.834824, 59.097885),
                Point.fromLngLat(10.432135, 59.096752),
                Point.fromLngLat(9.943392, 58.980966),
                Point.fromLngLat(9.872784, 58.954661)
            )
        ),
        SKAGERRAK(
            point = listOf<Point>(
                Point.fromLngLat(
                    (10.6500005722046 + 7.80000019073486) / 2,
                    (59.4000053405762 + 57.7000045776367) / 2
                ),
                Point.fromLngLat(10.819747, 58.834214),
                Point.fromLngLat(10.659842, 58.633816),
                Point.fromLngLat(9.447274, 58.778750),
                Point.fromLngLat(9.721280, 58.992255),
                Point.fromLngLat(9.745621, 58.927828),
                Point.fromLngLat(9.705459, 58.863280),
                Point.fromLngLat(9.376965, 58.781440),
                Point.fromLngLat(9.415504, 58.725254),
                Point.fromLngLat(9.351002, 58.750517)
            )
        ),
        SORLANDET(
            point = listOf<Point>(
                Point.fromLngLat(
                    (7.00000047683716 + 9.40000057220459) / 2,
                    (57.8000030517578 + 58.7500038146973) / 2
                ),
                Point.fromLngLat(9.265128, 58.726141),
                Point.fromLngLat(9.254580, 58.683996),
                Point.fromLngLat(9.179936, 58.634200),
                Point.fromLngLat(7.020881, 58.019233),
                Point.fromLngLat(7.023796, 58.053400),
                Point.fromLngLat(7.017550, 58.125596),
                Point.fromLngLat(9.322061, 58.769032),
                Point.fromLngLat(9.289549, 58.578107),
                Point.fromLngLat(9.118294, 58.317540)
            )
        ),
        WEST_NORWAY(
            point = listOf<Point>(
                Point.fromLngLat((4.4500002861023 + 7.00000047683716) / 2, (57.9000015258789 + 63) / 2),
                Point.fromLngLat(7.00000047683716, 57.9000015258789),
                Point.fromLngLat(7.00000047683716, 63.0),
                Point.fromLngLat(7.015314, 62.866498),
                Point.fromLngLat(6.936768, 58.038415),
                Point.fromLngLat(6.946345, 58.089076),
                Point.fromLngLat(6.969663, 58.126035)
            )
        ),
        TROMS_FINNMARK(
            point = listOf<Point>(
                Point.fromLngLat((14.5000009536743 + 31.5) / 2, (69 + 71.5) / 2),
                Point.fromLngLat(15.808968, 69.117936),
                Point.fromLngLat(16.514083, 69.059900),
                Point.fromLngLat(15.237582, 69.141215),
                Point.fromLngLat(16.631962, 68.977461),
                Point.fromLngLat(17.375895, 69.113155),
                Point.fromLngLat(17.729742, 69.145051),
                Point.fromLngLat(16.906940, 69.161739),
                Point.fromLngLat(16.455038, 69.204919),
                Point.fromLngLat(14.791494, 69.180035)
            )
        ),
        NORDLAND(
            point = listOf<Point>(
                Point.fromLngLat(
                    (6.00000047683716 + 17.5) / 2,
                    (63.0000038146973 + 69.0000076293945) / 2
                ),
                Point.fromLngLat(17.5, 63.0000038146973),
                Point.fromLngLat(17.5, 69.0000076293945),
                Point.fromLngLat(7.375687, 62.957132),
                Point.fromLngLat(15.705586, 68.989306),
                Point.fromLngLat(16.460252, 68.972062),
                Point.fromLngLat(15.133031, 69.005493),
                Point.fromLngLat(17.540029, 68.995042),
                Point.fromLngLat(17.075337, 69.010318),
                Point.fromLngLat(16.631962, 68.977461),
                Point.fromLngLat(14.505850, 68.988384)
            )
        )
    }