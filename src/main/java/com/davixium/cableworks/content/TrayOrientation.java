package com.davixium.cableworks.content;

/**
 * Where a tray layer sits in its block. A layer is modelled on the floor, facing north. It is turned first by its facing
 * (clockwise, seen from above), then laid onto the face it is mounted on.
 *
 * The mount is the block face the tray touches: 0 = down (floor), 1 = up (ceiling), 2 = north, 3 = south, 4 = west, 5 = east
 * (the same order as the game's Direction enum). Walls take the facings that run along them.
 *
 * Vectors are {x, y, z} with y up, relative to the block centre (in block units or 1/16 units, whichever the caller uses).
 * This class has no Minecraft types, so its rotations can be checked on their own.
 */
public final class TrayOrientation {
    public static final int DOWN = 0;
    public static final int UP = 1;
    public static final int NORTH = 2;
    public static final int SOUTH = 3;
    public static final int WEST = 4;
    public static final int EAST = 5;

    // One clockwise quarter turn about y: (x, z) -> (-z, x). Clockwise seen from above turns north into east.
    private static final int[][] QUARTER = {
            {0, 0, -1},
            {0, 1, 0},
            {1, 0, 0},
    };

    // Lays the floor (its bottom, normal -y) onto each mount's face.
    private static final int[][][] BASE = {
            {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}},    // DOWN: no change
            {{1, 0, 0}, {0, -1, 0}, {0, 0, -1}},  // UP: turn over (180 about x)
            {{1, 0, 0}, {0, 0, -1}, {0, 1, 0}},   // NORTH: 90 about x
            {{1, 0, 0}, {0, 0, 1}, {0, -1, 0}},   // SOUTH: -90 about x
            {{0, 1, 0}, {-1, 0, 0}, {0, 0, 1}},   // WEST: -90 about z
            {{0, -1, 0}, {1, 0, 0}, {0, 0, 1}},   // EAST: 90 about z
    };

    private TrayOrientation() {
    }

    /** The rotation for a layer: its facing (quarter turns clockwise from north), then its mount. */
    public static int[][] matrix(int mount, int facing) {
        return multiply(BASE[mount], power(QUARTER, Math.floorMod(facing, 4)));
    }

    /** Applies a rotation to a vector. */
    public static int[] apply(int[][] m, int[] v) {
        int[] r = new int[3];
        for (int i = 0; i < 3; i++)
            r[i] = m[i][0] * v[0] + m[i][1] * v[1] + m[i][2] * v[2];
        return r;
    }

    /** Applies a rotation to a point with real coordinates. */
    public static double[] apply(int[][] m, double[] v) {
        double[] r = new double[3];
        for (int i = 0; i < 3; i++)
            r[i] = m[i][0] * v[0] + m[i][1] * v[1] + m[i][2] * v[2];
        return r;
    }

    private static int[][] multiply(int[][] a, int[][] b) {
        int[][] r = new int[3][3];
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                for (int k = 0; k < 3; k++)
                    r[i][j] += a[i][k] * b[k][j];
        return r;
    }

    private static int[][] power(int[][] m, int k) {
        int[][] r = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
        for (int i = 0; i < k; i++)
            r = multiply(r, m);
        return r;
    }
}
