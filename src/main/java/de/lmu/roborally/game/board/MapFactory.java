package de.lmu.roborally.game.board;

import de.lmu.roborally.network.message.MapType;
import de.lmu.roborally.network.message.map.BoardType;
import de.lmu.roborally.network.message.map.Field;
import de.lmu.roborally.network.message.map.FieldType;
import de.lmu.roborally.network.message.map.Orientation;

import java.util.List;

public class MapFactory {

    public static Field[][][] createMap(MapType mapType) {

        int maxCol = 13;
        int maxRow = 10;

        Field[][][] map = new Field[maxCol][maxRow][];

        switch (mapType) {
            case DIZZY_HIGHWAY -> {

                // Initializing column 1/13

                map[0][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                map[0][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                Field antenna = new Field(FieldType.ANTENNA, BoardType.START_A);
                antenna.setOrientations(List.of(Orientation.RIGHT));
                map[0][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), antenna};

                map[0][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                map[0][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                map[0][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                // Initializing column 2/13

                map[1][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                map[1][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                Field wall12 = new Field(FieldType.WALL, BoardType.START_A);
                wall12.setOrientations(List.of(Orientation.TOP));
                map[1][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wall12};

                map[1][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                map[1][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                map[1][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                map[1][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};


                Field wall17 = new Field(FieldType.WALL, BoardType.START_A);
                wall17.setOrientations(List.of(Orientation.BOTTOM));
                map[1][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wall17};

                map[1][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                map[1][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                // Initializing column 3/13

                Field conveyor20 = new Field(FieldType.CONVEYOR_BELT, BoardType.START_A);
                conveyor20.setSpeed(1);
                conveyor20.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[2][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), conveyor20};

                map[2][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[2][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[2][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                Field wall24 = new Field(FieldType.WALL, BoardType.START_A);
                wall24.setOrientations(List.of(Orientation.RIGHT));
                map[2][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wall24};

                Field wall25 = new Field(FieldType.WALL, BoardType.START_A);
                wall25.setOrientations(List.of(Orientation.RIGHT));
                map[2][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wall25};

                map[2][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[2][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[2][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                Field conveyor29 = new Field(FieldType.CONVEYOR_BELT, BoardType.START_A);
                conveyor29.setSpeed(1);
                conveyor29.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[2][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), conveyor29};

                // Initializing column 4/13

                map[3][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[3][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[3][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[3][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[3][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[3][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[3][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field conveyor37 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor37.setSpeed(2);
                conveyor37.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[3][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor37};

                Field conveyor38 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor38.setSpeed(2);
                conveyor38.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[3][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor38};

                Field energy39 = new Field(FieldType.ENERGY_SPACE, BoardType.FIVE_B);
                energy39.setCount(1);
                map[3][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), energy39};

                // Initializing column 5/13

                Field conveyor40 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor40.setSpeed(2);
                conveyor40.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[4][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor40};

                Field conveyor41 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor41.setSpeed(2);
                conveyor41.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP, Orientation.RIGHT));
                map[4][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor41};

                Field conveyor42 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor42.setSpeed(2);
                conveyor42.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[4][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor42};

                Field conveyor43 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor43.setSpeed(2);
                conveyor43.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[4][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor43};

                Field conveyor44 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor44.setSpeed(2);
                conveyor44.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[4][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor44};

                Field conveyor45 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor45.setSpeed(2);
                conveyor45.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[4][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor45};

                Field conveyor46 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor46.setSpeed(2);
                conveyor46.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[4][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor46};

                Field conveyor47 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor47.setSpeed(2);
                conveyor47.setOrientations(List.of(Orientation.BOTTOM, Orientation.LEFT, Orientation.TOP));
                map[4][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor47};

                Field conveyor48 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor48.setSpeed(2);
                conveyor48.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT, Orientation.TOP));
                map[4][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor48};

                map[4][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                // Initializing column 6/13

                Field conveyor50 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor50.setSpeed(2);
                conveyor50.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[5][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor50};

                Field conveyor51 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor51.setSpeed(2);
                conveyor51.setOrientations(List.of(Orientation.LEFT, Orientation.TOP, Orientation.RIGHT));
                map[5][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor51};

                Field energy52 = new Field(FieldType.ENERGY_SPACE, BoardType.FIVE_B);
                energy52.setCount(1);
                map[5][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), energy52};

                map[5][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[5][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[5][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[5][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[5][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field conveyor58 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor58.setSpeed(2);
                conveyor58.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[5][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor58};

                map[5][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                // Initializing column 7/13

                map[6][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field conveyor61 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor61.setSpeed(2);
                conveyor61.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[6][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor61};

                map[6][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field wall63 = new Field(FieldType.WALL, BoardType.FIVE_B);
                wall63.setOrientations(List.of(Orientation.TOP));
                Field laser63 = new Field(FieldType.LASER, BoardType.FIVE_B);
                laser63.setCount(1);
                laser63.setOrientations(List.of(Orientation.TOP));
                map[6][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), wall63, laser63};

                Field laser64 = new Field(FieldType.LASER, BoardType.FIVE_B);
                laser64.setCount(1);
                laser64.setOrientations(List.of(Orientation.TOP));
                Field wall64 = new Field(FieldType.WALL, BoardType.FIVE_B);
                wall64.setOrientations(List.of(Orientation.BOTTOM));
                map[6][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), laser64, wall64};

                map[6][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field wall66 = new Field(FieldType.WALL, BoardType.FIVE_B);
                wall66.setOrientations(List.of(Orientation.LEFT));
                Field laser66 = new Field(FieldType.LASER, BoardType.FIVE_B);
                laser66.setCount(1);
                laser66.setOrientations(List.of(Orientation.LEFT));
                map[6][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), wall66, laser66};

                map[6][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field conveyor68 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor68.setSpeed(2);
                conveyor68.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[6][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor68};

                map[6][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                // Initializing column 8/13

                map[7][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field conveyor71 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor71.setSpeed(2);
                conveyor71.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[7][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor71};

                map[7][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field restart73 = new Field(FieldType.RESTART_POINT, BoardType.FIVE_B);
                restart73.setOrientations(List.of(Orientation.BOTTOM));
                map[7][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), restart73};

                map[7][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field energy75 = new Field(FieldType.ENERGY_SPACE, BoardType.FIVE_B);
                energy75.setCount(1);
                map[7][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), energy75};

                Field laser76 = new Field(FieldType.LASER, BoardType.FIVE_B);
                laser76.setCount(1);
                laser76.setOrientations(List.of(Orientation.LEFT));
                Field wall76 = new Field(FieldType.WALL, BoardType.FIVE_B);
                wall76.setOrientations(List.of(Orientation.RIGHT));
                map[7][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), laser76, wall76};

                map[7][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field conveyor78 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor78.setSpeed(2);
                conveyor78.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[7][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor78};

                map[7][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                // Initializing column 9/13

                map[8][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field conveyor81 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor81.setSpeed(2);
                conveyor81.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[8][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor81};

                map[8][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field laser83 = new Field(FieldType.LASER, BoardType.FIVE_B);
                laser83.setCount(1);
                laser83.setOrientations(List.of(Orientation.RIGHT));
                Field wall83 = new Field(FieldType.WALL, BoardType.FIVE_B);
                wall83.setOrientations(List.of(Orientation.LEFT));
                map[8][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), laser83, wall83};

                Field energy84 = new Field(FieldType.ENERGY_SPACE, BoardType.FIVE_B);
                energy84.setCount(1);
                map[8][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), energy84};

                map[8][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[8][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[8][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field conveyor88 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor88.setSpeed(2);
                conveyor88.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[8][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor88};

                map[8][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                // Initializing column 10/13

                map[9][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field conveyor91 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor91.setSpeed(2);
                conveyor91.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[9][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor91};

                map[9][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field wall93 = new Field(FieldType.WALL, BoardType.FIVE_B);
                wall93.setOrientations(List.of(Orientation.RIGHT));
                Field laser93 = new Field(FieldType.LASER, BoardType.FIVE_B);
                laser93.setCount(1);
                laser93.setOrientations(List.of(Orientation.RIGHT));
                map[9][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), wall93, laser93};

                map[9][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field laser95 = new Field(FieldType.LASER, BoardType.FIVE_B);
                laser95.setCount(1);
                laser95.setOrientations(List.of(Orientation.BOTTOM));
                Field wall95 = new Field(FieldType.WALL, BoardType.FIVE_B);
                wall95.setOrientations(List.of(Orientation.TOP));
                map[9][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), laser95, wall95};

                Field wall96 = new Field(FieldType.WALL, BoardType.FIVE_B);
                wall96.setOrientations(List.of(Orientation.BOTTOM));
                Field laser96 = new Field(FieldType.LASER, BoardType.FIVE_B);
                laser96.setCount(1);
                laser96.setOrientations(List.of(Orientation.BOTTOM));
                map[9][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), wall96, laser96};

                map[9][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field conveyor98 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor98.setSpeed(2);
                conveyor98.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[9][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor98};

                map[9][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                // Initializing column 11/13

                map[10][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field conveyor101 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor101.setSpeed(2);
                conveyor101.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[10][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor101};

                map[10][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[10][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[10][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[10][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[10][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field energy107 = new Field(FieldType.ENERGY_SPACE, BoardType.FIVE_B);
                energy107.setCount(1);
                map[10][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), energy107};

                Field conveyor108 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor108.setSpeed(2);
                conveyor108.setOrientations(List.of(Orientation.RIGHT, Orientation.BOTTOM, Orientation.LEFT));
                map[10][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor108};

                Field conveyor109 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor109.setSpeed(2);
                conveyor109.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[10][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor109};

                // Initializing column 12/13

                map[11][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

                Field conveyor111 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor111.setSpeed(2);
                conveyor111.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT, Orientation.BOTTOM));
                map[11][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor111};

                Field conveyor112 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor112.setSpeed(2);
                conveyor112.setOrientations(List.of(Orientation.TOP, Orientation.RIGHT, Orientation.BOTTOM));
                map[11][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor112};

                Field conveyor113 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor113.setSpeed(2);
                conveyor113.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[11][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor113};

                Field conveyor114 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor114.setSpeed(2);
                conveyor114.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[11][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor114};

                Field conveyor115 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor115.setSpeed(2);
                conveyor115.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[11][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor115};

                Field conveyor116 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor116.setSpeed(2);
                conveyor116.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[11][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor116};

                Field conveyor117 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor117.setSpeed(2);
                conveyor117.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[11][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor117};

                Field conveyor118 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor118.setSpeed(2);
                conveyor118.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM, Orientation.LEFT));
                map[11][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor118};

                Field conveyor119 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor119.setSpeed(2);
                conveyor119.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[11][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor119};

                // Initializing column 13/13

                Field energy120 = new Field(FieldType.ENERGY_SPACE, BoardType.FIVE_B);
                energy120.setCount(1);
                map[12][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), energy120};

                Field conveyor121 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor121.setSpeed(2);
                conveyor121.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[12][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor121};

                Field conveyor122 = new Field(FieldType.CONVEYOR_BELT, BoardType.FIVE_B);
                conveyor122.setSpeed(2);
                conveyor122.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[12][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), conveyor122};

                Field checkpoint123 = new Field(FieldType.CHECK_POINT, BoardType.FIVE_B);
                checkpoint123.setCount(1);
                map[12][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B), checkpoint123};

                map[12][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[12][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[12][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[12][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[12][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};
                map[12][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FIVE_B)};

            }

            case LOST_BEARINGS -> {

                // Initializing column 1/13

                Field restart00 = new Field(FieldType.RESTART_POINT, BoardType.START_A);
                restart00.setOrientations(List.of(Orientation.RIGHT));
                map[0][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), restart00};

                map[0][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                Field antenna = new Field(FieldType.ANTENNA, BoardType.START_A);
                antenna.setOrientations(List.of(Orientation.RIGHT));
                map[0][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), antenna};

                map[0][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                map[0][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                // Initializing column 2/13

                map[1][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[1][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                Field wall12 = new Field(FieldType.WALL, BoardType.START_A);
                wall12.setOrientations(List.of(Orientation.TOP));
                map[1][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wall12};

                map[1][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[1][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};
                map[1][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                map[1][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                Field wall17 = new Field(FieldType.WALL, BoardType.START_A);
                wall17.setOrientations(List.of(Orientation.BOTTOM));
                map[1][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wall17};

                map[1][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};
                map[1][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                // Initializing column 3/13

                Field conveyor20 = new Field(FieldType.CONVEYOR_BELT, BoardType.START_A);
                conveyor20.setSpeed(1);
                conveyor20.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[2][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), conveyor20};

                map[2][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[2][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[2][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                Field wall24 = new Field(FieldType.WALL, BoardType.START_A);
                wall24.setOrientations(List.of(Orientation.RIGHT));
                map[2][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wall24};

                Field wall25 = new Field(FieldType.WALL, BoardType.START_A);
                wall25.setOrientations(List.of(Orientation.RIGHT));
                map[2][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wall25};

                map[2][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[2][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[2][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                Field conveyor29 = new Field(FieldType.CONVEYOR_BELT, BoardType.START_A);
                conveyor29.setSpeed(1);
                conveyor29.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[2][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), conveyor29};

                // Initializing column 4/13

                map[3][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field conveyor31 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor31.setSpeed(1);
                conveyor31.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[3][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor31};

                map[3][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[3][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[3][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[3][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[3][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[3][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field conveyor38 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor38.setSpeed(1);
                conveyor38.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[3][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor38};

                map[3][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                // Initializing column 5/13

                Field conveyor40 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor40.setSpeed(1);
                conveyor40.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[4][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor40};

                Field conveyor41 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor41.setSpeed(1);
                conveyor41.setOrientations(List.of(Orientation.LEFT, Orientation.TOP));
                map[4][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor41};

                map[4][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[4][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[4][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field check45 = new Field(FieldType.CHECK_POINT, BoardType.ONE_A);
                check45.setCount(2);
                map[4][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), check45};

                map[4][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[4][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field conveyor48 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor48.setSpeed(1);
                conveyor48.setOrientations(List.of(Orientation.BOTTOM, Orientation.LEFT));
                map[4][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor48};

                Field conveyor49 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor49.setSpeed(1);
                conveyor49.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[4][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor49};

                // Initializing column 6/13

                map[5][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[5][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field energy52 = new Field(FieldType.ENERGY_SPACE, BoardType.ONE_A);
                energy52.setCount(1);
                map[5][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), energy52};

                Field conveyor53 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor53.setSpeed(2);
                conveyor53.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[5][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor53};

                Field gear54 = new Field(FieldType.GEAR, BoardType.ONE_A);
                gear54.setOrientations(List.of(Orientation.COUNTERCLOCKWISE));
                map[5][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), gear54};

                Field gear55 = new Field(FieldType.GEAR, BoardType.ONE_A);
                gear55.setOrientations(List.of(Orientation.CLOCKWISE));
                map[5][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), gear55};

                Field conveyor56 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor56.setSpeed(2);
                conveyor56.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[5][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor56};

                Field energy57 = new Field(FieldType.ENERGY_SPACE, BoardType.ONE_A);
                energy57.setCount(1);
                map[5][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), energy57};

                map[5][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[5][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                // Initializing column 7/13

                map[6][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field conveyor61 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor61.setSpeed(1);
                conveyor61.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[6][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor61};

                map[6][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A),
                        new Field(FieldType.PIT, BoardType.ONE_A)};

                Field wall63 = new Field(FieldType.WALL, BoardType.ONE_A);
                wall63.setOrientations(List.of(Orientation.LEFT));
                Field laser63 = new Field(FieldType.LASER, BoardType.ONE_A);
                laser63.setCount(1);
                laser63.setOrientations(List.of(Orientation.LEFT));
                map[6][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), wall63, laser63};

                map[6][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[6][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field laser66 = new Field(FieldType.LASER, BoardType.ONE_A);
                laser66.setCount(1);
                laser66.setOrientations(List.of(Orientation.RIGHT));
                Field wall66 = new Field(FieldType.WALL, BoardType.ONE_A);
                wall66.setOrientations(List.of(Orientation.LEFT));
                map[6][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), laser66, wall66};

                map[6][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A),
                        new Field(FieldType.PIT, BoardType.ONE_A)};

                map[6][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[6][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                // Initializing column 8/13

                map[7][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field conveyor71 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor71.setSpeed(1);
                conveyor71.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[7][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor71};

                map[7][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field laser73 = new Field(FieldType.LASER, BoardType.ONE_A);
                laser73.setCount(1);
                laser73.setOrientations(List.of(Orientation.LEFT));
                map[7][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), laser73};

                Field energy74 = new Field(FieldType.ENERGY_SPACE, BoardType.ONE_A);
                energy74.setCount(1);
                map[7][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), energy74};

                Field gear75 = new Field(FieldType.GEAR, BoardType.ONE_A);
                gear75.setOrientations(List.of(Orientation.CLOCKWISE));
                map[7][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), gear75};

                Field laser76 = new Field(FieldType.LASER, BoardType.ONE_A);
                laser76.setCount(1);
                laser76.setOrientations(List.of(Orientation.RIGHT));
                map[7][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), laser76};

                map[7][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[7][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[7][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                // Initializing column 9/13

                map[8][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field conveyor81 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor81.setSpeed(1);
                conveyor81.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[8][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor81};

                Field check82 = new Field(FieldType.CHECK_POINT, BoardType.ONE_A);
                check82.setCount(3);
                map[8][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), check82};

                Field laser83 = new Field(FieldType.LASER, BoardType.ONE_A);
                laser83.setCount(1);
                laser83.setOrientations(List.of(Orientation.LEFT));
                map[8][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), laser83};

                Field gear84 = new Field(FieldType.GEAR, BoardType.ONE_A);
                gear84.setOrientations(List.of(Orientation.COUNTERCLOCKWISE));
                map[8][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), gear84};

                Field energy85 = new Field(FieldType.ENERGY_SPACE, BoardType.ONE_A);
                energy85.setCount(1);
                map[8][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), energy85};

                Field laser86 = new Field(FieldType.LASER, BoardType.ONE_A);
                laser86.setCount(1);
                laser86.setOrientations(List.of(Orientation.RIGHT));
                map[8][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), laser86};

                Field check87 = new Field(FieldType.CHECK_POINT, BoardType.ONE_A);
                check87.setCount(4);
                map[8][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), check87};

                map[8][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[8][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                // Initializing column 10/13

                map[9][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field conveyor91 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor91.setSpeed(1);
                conveyor91.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[9][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor91};

                map[9][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A),
                        new Field(FieldType.PIT, BoardType.ONE_A)};

                Field laser93 = new Field(FieldType.LASER, BoardType.ONE_A);
                laser93.setCount(1);
                laser93.setOrientations(List.of(Orientation.LEFT));
                Field wall93 = new Field(FieldType.WALL, BoardType.ONE_A);
                wall93.setOrientations(List.of(Orientation.RIGHT));
                map[9][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), laser93, wall93};

                map[9][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[9][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field wall96 = new Field(FieldType.WALL, BoardType.ONE_A);
                wall96.setOrientations(List.of(Orientation.RIGHT));
                Field laser96 = new Field(FieldType.LASER, BoardType.ONE_A);
                laser96.setCount(1);
                laser96.setOrientations(List.of(Orientation.RIGHT));
                map[9][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), wall96, laser96};

                map[9][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A),
                        new Field(FieldType.PIT, BoardType.ONE_A)};

                map[9][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[9][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                // Initializing column 11/13

                map[10][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[10][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field energy102 = new Field(FieldType.ENERGY_SPACE, BoardType.ONE_A);
                energy102.setCount(1);
                map[10][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), energy102};

                Field conveyor103 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor103.setSpeed(2);
                conveyor103.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[10][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor103};

                Field gear104 = new Field(FieldType.GEAR, BoardType.ONE_A);
                gear104.setOrientations(List.of(Orientation.CLOCKWISE));
                map[10][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), gear104};

                Field gear105 = new Field(FieldType.GEAR, BoardType.ONE_A);
                gear105.setOrientations(List.of(Orientation.COUNTERCLOCKWISE));
                map[10][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), gear105};

                Field conveyor106 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor106.setSpeed(2);
                conveyor106.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[10][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor106};

                Field energy107 = new Field(FieldType.ENERGY_SPACE, BoardType.ONE_A);
                energy107.setCount(1);
                map[10][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), energy107};

                map[10][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[10][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                // Initializing column 12/13

                Field conveyor110 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor110.setSpeed(1);
                conveyor110.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[11][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor110};

                Field conveyor111 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor111.setSpeed(1);
                conveyor111.setOrientations(List.of(Orientation.TOP, Orientation.RIGHT));
                map[11][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor111};

                map[11][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[11][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field check114 = new Field(FieldType.CHECK_POINT, BoardType.ONE_A);
                check114.setCount(1);
                map[11][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), check114};

                map[11][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[11][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[11][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field conveyor118 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor118.setSpeed(1);
                conveyor118.setOrientations(List.of(Orientation.RIGHT, Orientation.BOTTOM));
                map[11][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor118};

                Field conveyor119 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor119.setSpeed(1);
                conveyor119.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[11][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor119};

                // Initializing column 13/13

                map[12][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field conveyor121 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor121.setSpeed(1);
                conveyor121.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[12][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor121};

                map[12][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[12][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[12][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[12][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[12][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
                map[12][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};

                Field conveyor128 = new Field(FieldType.CONVEYOR_BELT, BoardType.ONE_A);
                conveyor128.setSpeed(1);
                conveyor128.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[12][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A), conveyor128};

                map[12][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.ONE_A)};
            }

            case DEATH_TRAP -> {

                // Initializing column 1/13

                map[0][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                Field check01 = new Field(FieldType.CHECK_POINT, BoardType.TWO_A);
                check01.setCount(5);
                map[0][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), check01};

                map[0][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};
                map[0][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};
                map[0][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                Field conveyor05 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor05.setSpeed(1);
                conveyor05.setOrientations(List.of(Orientation.BOTTOM, Orientation.RIGHT));
                map[0][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor05};

                Field conveyor06 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor06.setSpeed(1);
                conveyor06.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[0][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor06};

                Field conveyor07 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor07.setSpeed(1);
                conveyor07.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[0][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor07};

                Field conveyor08 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor08.setSpeed(1);
                conveyor08.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[0][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor08};

                map[0][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                // Initializing column 2/13

                map[1][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                Field push11 = new Field(FieldType.PUSH_PANEL, BoardType.TWO_A);
                push11.setRegisters(List.of(1, 3, 5));
                push11.setOrientations(List.of(Orientation.BOTTOM));
                Field wall11 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall11.setOrientations(List.of(Orientation.TOP));
                map[1][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), push11, wall11};

                map[1][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A),
                        new Field(FieldType.PIT, BoardType.TWO_A)};

                map[1][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                Field conveyor14 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor14.setSpeed(1);
                conveyor14.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[1][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor14};

                Field conveyor15 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor15.setSpeed(1);
                conveyor15.setOrientations(List.of(Orientation.LEFT, Orientation.TOP));
                map[1][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor15};

                Field wall16 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall16.setOrientations(List.of(Orientation.RIGHT));
                map[1][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), wall16};

                Field check17 = new Field(FieldType.CHECK_POINT, BoardType.TWO_A);
                check17.setCount(1);
                map[1][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), check17};

                Field push18 = new Field(FieldType.PUSH_PANEL, BoardType.TWO_A);
                push18.setRegisters(List.of(1, 3, 5));
                push18.setOrientations(List.of(Orientation.RIGHT));
                Field wall18 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall18.setOrientations(List.of(Orientation.LEFT));
                map[1][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), push18, wall18};

                map[1][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                // Initializing column 3/13

                Field conveyor20 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor20.setSpeed(1);
                conveyor20.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[2][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor20};

                map[2][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                Field push22 = new Field(FieldType.PUSH_PANEL, BoardType.TWO_A);
                push22.setRegisters(List.of(2, 4));
                push22.setOrientations(List.of(Orientation.RIGHT));
                Field wall22 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall22.setOrientations(List.of(Orientation.LEFT));
                map[2][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), push22, wall22};

                Field energy23 = new Field(FieldType.ENERGY_SPACE, BoardType.TWO_A);
                energy23.setCount(1);
                map[2][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), energy23};

                map[2][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};
                map[2][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                map[2][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A),
                        new Field(FieldType.PIT, BoardType.TWO_A)};

                Field push27 = new Field(FieldType.PUSH_PANEL, BoardType.TWO_A);
                push27.setRegisters(List.of(2, 4));
                push27.setOrientations(List.of(Orientation.TOP));
                Field wall27 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall27.setOrientations(List.of(Orientation.BOTTOM));
                map[2][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), push27, wall27};

                map[2][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A),
                        new Field(FieldType.PIT, BoardType.TWO_A)};

                map[2][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                // Initializing column 4/13

                Field conveyor30 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor30.setSpeed(1);
                conveyor30.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[3][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor30};

                Field wall31 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall31.setOrientations(List.of(Orientation.BOTTOM));
                map[3][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), wall31};

                map[3][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A),
                        new Field(FieldType.PIT, BoardType.TWO_A)};

                map[3][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                map[3][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A),
                        new Field(FieldType.PIT, BoardType.TWO_A)};

                Field push35 = new Field(FieldType.PUSH_PANEL, BoardType.TWO_A);
                push35.setRegisters(List.of(1, 3, 5));
                push35.setOrientations(List.of(Orientation.TOP));
                Field wall35 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall35.setOrientations(List.of(Orientation.BOTTOM));
                map[3][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), push35, wall35};

                map[3][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                Field energy37 = new Field(FieldType.ENERGY_SPACE, BoardType.TWO_A);
                energy37.setCount(1);
                map[3][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), energy37};

                map[3][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};
                map[3][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                // Initializing column 5/13

                Field conveyor40 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor40.setSpeed(1);
                conveyor40.setOrientations(List.of(Orientation.LEFT, Orientation.BOTTOM));
                map[4][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor40};

                Field conveyor41 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor41.setSpeed(1);
                conveyor41.setOrientations(List.of(Orientation.TOP, Orientation.RIGHT));
                map[4][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor41};

                Field energy42 = new Field(FieldType.ENERGY_SPACE, BoardType.TWO_A);
                energy42.setCount(1);
                map[4][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), energy42};

                Field push43 = new Field(FieldType.PUSH_PANEL, BoardType.TWO_A);
                push43.setRegisters(List.of(2, 4));
                push43.setOrientations(List.of(Orientation.TOP));
                Field wall43 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall43.setOrientations(List.of(Orientation.BOTTOM));
                map[4][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), push43, wall43};

                Field check44 = new Field(FieldType.CHECK_POINT, BoardType.TWO_A);
                check44.setCount(2);
                map[4][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), check44};

                Field push45 = new Field(FieldType.PUSH_PANEL, BoardType.TWO_A);
                push45.setRegisters(List.of(2, 4));
                push45.setOrientations(List.of(Orientation.BOTTOM));
                Field wall45 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall45.setOrientations(List.of(Orientation.TOP));
                map[4][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), push45, wall45};

                Field energy46 = new Field(FieldType.ENERGY_SPACE, BoardType.TWO_A);
                energy46.setCount(1);
                map[4][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), energy46};

                map[4][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                Field conveyor48 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor48.setSpeed(1);
                conveyor48.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[4][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor48};

                map[4][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                // Initializing column 6/13

                map[5][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                Field conveyor51 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor51.setSpeed(1);
                conveyor51.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[5][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor51};

                map[5][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};
                map[5][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};
                map[5][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                Field wall55 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall55.setOrientations(List.of(Orientation.BOTTOM));
                map[5][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), wall55};

                map[5][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};
                map[5][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};


                Field conveyor58 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor58.setSpeed(1);
                conveyor58.setOrientations(List.of(Orientation.BOTTOM, Orientation.LEFT));
                map[5][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor58};

                Field conveyor59 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor59.setSpeed(1);
                conveyor59.setOrientations(List.of(Orientation.RIGHT, Orientation.TOP));
                map[5][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor59};

                // Initializing column 7/13

                map[6][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};
                map[6][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                Field energy62 = new Field(FieldType.ENERGY_SPACE, BoardType.TWO_A);
                energy62.setCount(1);
                map[6][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), energy62};

                map[6][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                Field push64 = new Field(FieldType.PUSH_PANEL, BoardType.TWO_A);
                push64.setRegisters(List.of(1, 3, 5));
                push64.setOrientations(List.of(Orientation.BOTTOM));
                Field wall64 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall64.setOrientations(List.of(Orientation.TOP));
                map[6][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), push64, wall64};

                map[6][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A),
                        new Field(FieldType.PIT, BoardType.TWO_A)};

                map[6][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                map[6][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A),
                        new Field(FieldType.PIT, BoardType.TWO_A)};

                Field wall68 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall68.setOrientations(List.of(Orientation.TOP));
                map[6][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), wall68};

                Field conveyor69 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor69.setSpeed(1);
                conveyor69.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[6][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor69};

                // Initializing column 8/13

                map[7][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                map[7][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A),
                        new Field(FieldType.PIT, BoardType.TWO_A)};

                Field push72 = new Field(FieldType.PUSH_PANEL, BoardType.TWO_A);
                push72.setRegisters(List.of(2, 4));
                push72.setOrientations(List.of(Orientation.BOTTOM));
                Field wall72 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall72.setOrientations(List.of(Orientation.TOP));
                map[7][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), push72, wall72};

                map[7][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A),
                        new Field(FieldType.PIT, BoardType.TWO_A)};

                map[7][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};
                map[7][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                Field energy76 = new Field(FieldType.ENERGY_SPACE, BoardType.TWO_A);
                energy76.setCount(1);
                map[7][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), energy76};

                Field push77 = new Field(FieldType.PUSH_PANEL, BoardType.TWO_A);
                push77.setRegisters(List.of(2, 4));
                push77.setOrientations(List.of(Orientation.LEFT));
                Field wall77 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall77.setOrientations(List.of(Orientation.RIGHT));
                map[7][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), push77, wall77};

                Field check78 = new Field(FieldType.CHECK_POINT, BoardType.TWO_A);
                check78.setCount(3);
                map[7][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), check78};

                Field conveyor79 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor79.setSpeed(1);
                conveyor79.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[7][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor79};

                // Initializing 9/13

                map[8][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                Field push81 = new Field(FieldType.PUSH_PANEL, BoardType.TWO_A);
                push81.setRegisters(List.of(1, 3, 5));
                push81.setOrientations(List.of(Orientation.LEFT));
                Field wall81 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall81.setOrientations(List.of(Orientation.RIGHT));
                map[8][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), push81, wall81};

                Field check82 = new Field(FieldType.CHECK_POINT, BoardType.TWO_A);
                check82.setCount(4);
                map[8][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), check82};

                Field wall83 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall83.setOrientations(List.of(Orientation.LEFT));
                map[8][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), wall83};

                Field conveyor84 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor84.setSpeed(1);
                conveyor84.setOrientations(List.of(Orientation.RIGHT, Orientation.BOTTOM));
                map[8][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor84};

                Field conveyor85 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor85.setSpeed(1);
                conveyor85.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[8][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor85};

                map[8][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                map[8][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A),
                        new Field(FieldType.PIT, BoardType.TWO_A)};

                Field push88 = new Field(FieldType.PUSH_PANEL, BoardType.TWO_A);
                push88.setRegisters(List.of(1, 3, 5));
                push88.setOrientations(List.of(Orientation.TOP));
                Field wall88 = new Field(FieldType.WALL, BoardType.TWO_A);
                wall88.setOrientations(List.of(Orientation.BOTTOM));
                map[8][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), push88, wall88};

                Field conveyor89 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor89.setSpeed(1);
                conveyor89.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[8][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor89};

                // Initializing column 10/13

                map[9][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                Field conveyor91 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor91.setSpeed(1);
                conveyor91.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[9][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor91};

                Field conveyor92 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor92.setSpeed(1);
                conveyor92.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[9][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor92};

                Field conveyor93 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor93.setSpeed(1);
                conveyor93.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[9][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor93};

                Field conveyor94 = new Field(FieldType.CONVEYOR_BELT, BoardType.TWO_A);
                conveyor94.setSpeed(1);
                conveyor94.setOrientations(List.of(Orientation.TOP, Orientation.LEFT));
                map[9][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A), conveyor94};

                map[9][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};
                map[9][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};
                map[9][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};
                map[9][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};
                map[9][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.TWO_A)};

                // Initializing column 11/13

                Field conveyor100 = new Field(FieldType.CONVEYOR_BELT, BoardType.START_A);
                conveyor100.setSpeed(1);
                conveyor100.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[10][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), conveyor100};

                map[10][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[10][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[10][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                Field wall104 = new Field(FieldType.WALL, BoardType.START_A);
                wall104.setOrientations(List.of(Orientation.LEFT));
                map[10][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wall104};

                Field wall105 = new Field(FieldType.WALL, BoardType.START_A);
                wall105.setOrientations(List.of(Orientation.LEFT));
                map[10][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wall105};

                map[10][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[10][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[10][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                Field conveyor109 = new Field(FieldType.CONVEYOR_BELT, BoardType.START_A);
                conveyor109.setSpeed(1);
                conveyor109.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[10][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), conveyor109};

                // Initializing column 12/13

                map[11][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                map[11][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                Field wall112 = new Field(FieldType.WALL, BoardType.START_A);
                wall112.setOrientations(List.of(Orientation.TOP));
                map[11][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wall112};

                map[11][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                map[11][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};
                map[11][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                map[11][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                Field wall117 = new Field(FieldType.WALL, BoardType.START_A);
                wall117.setOrientations(List.of(Orientation.BOTTOM));
                map[11][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wall117};

                map[11][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                map[11][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                // Initializing column 13/13

                map[12][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[12][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[12][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                map[12][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                map[12][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                Field antenna = new Field(FieldType.ANTENNA, BoardType.START_A);
                antenna.setOrientations(List.of(Orientation.LEFT));
                map[12][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), antenna};

                map[12][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                map[12][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[12][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                Field restart129 = new Field(FieldType.RESTART_POINT, BoardType.START_A);
                restart129.setOrientations(List.of(Orientation.LEFT));
                map[12][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), restart129};
            }

            case EXTRA_CRISPY -> {

                // Initializing column 1/13

                Field restart00 = new Field(FieldType.RESTART_POINT, BoardType.START_A);
                restart00.setOrientations(List.of(Orientation.RIGHT));
                map[0][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), restart00};

                map[0][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                map[0][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                Field antenna = new Field(FieldType.ANTENNA, BoardType.START_A);
                antenna.setOrientations(List.of(Orientation.RIGHT));
                map[0][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), antenna};

                map[0][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                map[0][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                map[0][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                // Initializing column 2/13

                map[1][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                map[1][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                Field wall12 = new Field(FieldType.WALL, BoardType.START_A);
                wall12.setOrientations(List.of(Orientation.TOP));
                map[1][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wall12};

                map[1][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                map[1][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                map[1][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                map[1][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                Field wall17 = new Field(FieldType.WALL, BoardType.START_A);
                wall17.setOrientations(List.of(Orientation.BOTTOM));
                map[1][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wall17};

                map[1][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A),
                        new Field(FieldType.START_POINT, BoardType.START_A)};

                map[1][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                // Initializing column 3/13

                Field conveyor20 = new Field(FieldType.CONVEYOR_BELT, BoardType.START_A);
                conveyor20.setSpeed(1);
                conveyor20.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[2][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), conveyor20};

                map[2][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[2][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[2][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                Field wall24 = new Field(FieldType.WALL, BoardType.START_A);
                wall24.setOrientations(List.of(Orientation.RIGHT));
                map[2][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wall24};

                Field wall25 = new Field(FieldType.WALL, BoardType.START_A);
                wall25.setOrientations(List.of(Orientation.RIGHT));
                map[2][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wall25};

                map[2][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[2][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[2][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                Field conveyor29 = new Field(FieldType.CONVEYOR_BELT, BoardType.START_A);
                conveyor29.setSpeed(1);
                conveyor29.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[2][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), conveyor29};

                // Initializing column 4/13

                map[3][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[3][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[3][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[3][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                Field energy34 = new Field(FieldType.ENERGY_SPACE, BoardType.FOUR_A);
                energy34.setCount(1);
                Field wall34 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall34.setOrientations(List.of(Orientation.TOP));
                map[3][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), energy34, wall34};

                Field wall35 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall35.setOrientations(List.of(Orientation.BOTTOM));
                map[3][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), wall35};

                map[3][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[3][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[3][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                Field energy39 = new Field(FieldType.ENERGY_SPACE, BoardType.FOUR_A);
                energy39.setCount(1);
                map[3][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), energy39};

                // Initializing column 5/13

                Field conveyor40 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor40.setSpeed(2);
                conveyor40.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[4][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor40};

                Field conveyor41 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor41.setSpeed(2);
                conveyor41.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[4][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor41};

                Field conveyor42 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor42.setSpeed(2);
                conveyor42.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[4][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor42};

                Field conveyor43 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor43.setSpeed(2);
                conveyor43.setOrientations(List.of(Orientation.RIGHT, Orientation.TOP));
                map[4][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor43};

                map[4][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[4][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                Field conveyor46 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor46.setSpeed(2);
                conveyor46.setOrientations(List.of(Orientation.RIGHT, Orientation.BOTTOM));
                map[4][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor46};

                Field conveyor47 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor47.setSpeed(2);
                conveyor47.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[4][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor47};

                Field conveyor48 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor48.setSpeed(2);
                conveyor48.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[4][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor48};

                Field laser49 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser49.setCount(1);
                laser49.setOrientations(List.of(Orientation.RIGHT));
                Field wall49 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall49.setOrientations(List.of(Orientation.LEFT));
                Field laser49n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser49n2.setCount(1);
                laser49n2.setOrientations(List.of(Orientation.LEFT));
                map[4][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), laser49, wall49, laser49n2};

                // Initializing column 6/13

                map[5][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[5][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                Field laser52 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser52.setCount(1);
                laser52.setOrientations(List.of(Orientation.BOTTOM));
                Field wall52 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall52.setOrientations(List.of(Orientation.TOP));
                Field check52 = new Field(FieldType.CHECK_POINT, BoardType.FOUR_A);
                check52.setCount(4);
                Field laser52n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser52n2.setCount(1);
                laser52n2.setOrientations(List.of(Orientation.TOP));
                map[5][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        laser52, wall52, laser52n2, check52};

                Field conveyor53 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor53.setSpeed(2);
                conveyor53.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                Field laser53 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser53.setCount(1);
                laser53.setOrientations(List.of(Orientation.BOTTOM));
                Field laser53n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser53n2.setCount(1);
                laser53n2.setOrientations(List.of(Orientation.TOP));
                map[5][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        conveyor53, laser53, laser53n2};

                Field laser54 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser54.setCount(1);
                laser54.setOrientations(List.of(Orientation.BOTTOM));
                Field laser54n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser54n2.setCount(1);
                laser54n2.setOrientations(List.of(Orientation.TOP));
                map[5][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), laser54, laser54n2};

                Field laser55 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser55.setCount(1);
                laser55.setOrientations(List.of(Orientation.BOTTOM));
                Field laser55n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser55n2.setCount(1);
                laser55n2.setOrientations(List.of(Orientation.TOP));
                map[5][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), laser55, laser55n2};

                Field conveyor56 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor56.setSpeed(2);
                conveyor56.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                Field laser56 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser56.setCount(1);
                laser56.setOrientations(List.of(Orientation.BOTTOM));
                Field laser56n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser56n2.setCount(1);
                laser56n2.setOrientations(List.of(Orientation.TOP));
                map[5][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor56, laser56, laser56n2};

                Field laser57 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser57.setCount(1);
                laser57.setOrientations(List.of(Orientation.TOP));
                Field wall57 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall57.setOrientations(List.of(Orientation.BOTTOM));
                Field check57 = new Field(FieldType.CHECK_POINT, BoardType.FOUR_A);
                check57.setCount(2);
                Field laser57n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser57n2.setCount(1);
                laser57n2.setOrientations(List.of(Orientation.BOTTOM));
                map[5][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        laser57, wall57, laser57n2, check57};

                map[5][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                Field laser59 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser59.setCount(1);
                laser59.setOrientations(List.of(Orientation.RIGHT));
                Field laser59n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser59n2.setCount(1);
                laser59n2.setOrientations(List.of(Orientation.LEFT));
                map[5][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), laser59, laser59n2};

                // Initializing column 7/13

                map[6][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                Field conveyor61 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor61.setSpeed(1);
                conveyor61.setOrientations(List.of(Orientation.BOTTOM, Orientation.RIGHT));
                map[6][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor61};

                map[6][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        new Field(FieldType.PIT, BoardType.FOUR_A)};

                map[6][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        new Field(FieldType.PIT, BoardType.FOUR_A)};

                Field gear64 = new Field(FieldType.GEAR, BoardType.FOUR_A);
                gear64.setOrientations(List.of(Orientation.CLOCKWISE));
                map[6][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), gear64};

                Field wall65 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall65.setOrientations(List.of(Orientation.LEFT));
                map[6][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), wall65};

                map[6][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        new Field(FieldType.PIT, BoardType.FOUR_A)};

                map[6][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        new Field(FieldType.PIT, BoardType.FOUR_A)};

                map[6][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                Field laser69 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser69.setCount(1);
                laser69.setOrientations(List.of(Orientation.LEFT));
                Field wall69 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall69.setOrientations(List.of(Orientation.RIGHT));
                Field laser69n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser69n2.setCount(1);
                laser69n2.setOrientations(List.of(Orientation.RIGHT));
                map[6][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        laser69, wall69, laser69n2};

                // Initializing column 8/13

                map[7][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                Field conveyor71 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor71.setSpeed(1);
                conveyor71.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[7][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor71};

                map[7][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                Field laser73 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser73.setCount(1);
                laser73.setOrientations(List.of(Orientation.RIGHT));
                Field wall73 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall73.setOrientations(List.of(Orientation.LEFT));
                Field laser73n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser73n2.setCount(1);
                laser73n2.setOrientations(List.of(Orientation.LEFT));
                map[7][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        laser73, wall73, laser73n2};

                map[7][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                Field energy75 = new Field(FieldType.ENERGY_SPACE, BoardType.FOUR_A);
                energy75.setCount(1);
                map[7][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), energy75};

                Field laser76 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser76.setCount(1);
                laser76.setOrientations(List.of(Orientation.RIGHT));
                Field wall76 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall76.setOrientations(List.of(Orientation.LEFT));
                Field laser76n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser76n2.setCount(1);
                laser76n2.setOrientations(List.of(Orientation.LEFT));
                map[7][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        laser76, wall76, laser76n2};

                map[7][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[7][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[7][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                // Initializing column 9/13

                Field energy80 = new Field(FieldType.ENERGY_SPACE, BoardType.FOUR_A);
                energy80.setCount(1);
                map[8][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), energy80};

                map[8][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[8][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                Field laser83 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser83.setCount(1);
                laser83.setOrientations(List.of(Orientation.LEFT));
                Field wall83 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall83.setOrientations(List.of(Orientation.RIGHT));
                Field laser83n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser83n2.setCount(1);
                laser83n2.setOrientations(List.of(Orientation.RIGHT));
                map[8][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        laser83, wall83, laser83n2};

                map[8][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[8][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                Field laser86 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser86.setCount(1);
                laser86.setOrientations(List.of(Orientation.LEFT));
                Field wall86 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall86.setOrientations(List.of(Orientation.RIGHT));
                Field laser86n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser86n2.setCount(1);
                laser86n2.setOrientations(List.of(Orientation.RIGHT));
                map[8][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        laser86, wall86, laser86n2};

                map[8][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                Field conveyor88 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor88.setSpeed(1);
                conveyor88.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[8][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor88};

                map[8][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                // Initializing column 10/13

                Field laser90 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser90.setCount(1);
                laser90.setOrientations(List.of(Orientation.RIGHT));
                Field wall90 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall90.setOrientations(List.of(Orientation.LEFT));
                Field laser90n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser90n2.setCount(1);
                laser90n2.setOrientations(List.of(Orientation.LEFT));
                map[9][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        laser90, wall90, laser90n2};

                map[9][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                map[9][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        new Field(FieldType.PIT, BoardType.FOUR_A)};
                map[9][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        new Field(FieldType.PIT, BoardType.FOUR_A)};

                Field wall94 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall94.setOrientations(List.of(Orientation.RIGHT));
                map[9][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), wall94};

                Field gear95 = new Field(FieldType.GEAR, BoardType.FOUR_A);
                gear95.setOrientations(List.of(Orientation.COUNTERCLOCKWISE));
                map[9][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), gear95};

                map[9][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        new Field(FieldType.PIT, BoardType.FOUR_A)};
                map[9][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        new Field(FieldType.PIT, BoardType.FOUR_A)};

                Field conveyor98 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor98.setSpeed(1);
                conveyor98.setOrientations(List.of(Orientation.TOP, Orientation.LEFT));
                map[9][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor98};

                map[9][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                // Initializing column 11/13

                Field laser100 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser100.setCount(1);
                laser100.setOrientations(List.of(Orientation.RIGHT));
                Field laser100n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser100n2.setCount(1);
                laser100n2.setOrientations(List.of(Orientation.LEFT));
                map[10][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), laser100, laser100n2};

                map[10][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                Field laser102 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser102.setCount(1);
                laser102.setOrientations(List.of(Orientation.BOTTOM));
                Field wall102 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall102.setOrientations(List.of(Orientation.TOP));
                Field check102 = new Field(FieldType.CHECK_POINT, BoardType.FOUR_A);
                check102.setCount(1);
                Field laser102n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser102n2.setCount(1);
                laser102n2.setOrientations(List.of(Orientation.TOP));
                map[10][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        laser102, wall102, laser102n2, check102};

                Field conveyor103 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor103.setSpeed(2);
                conveyor103.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                Field laser103 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser103.setCount(1);
                laser103.setOrientations(List.of(Orientation.BOTTOM));
                Field laser103n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser103n2.setCount(1);
                laser103n2.setOrientations(List.of(Orientation.TOP));
                map[10][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        conveyor103, laser103, laser103n2};

                Field laser104 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser104.setCount(1);
                laser104.setOrientations(List.of(Orientation.BOTTOM));
                Field laser104n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser104n2.setCount(1);
                laser104n2.setOrientations(List.of(Orientation.TOP));
                map[10][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        laser104, laser104n2};

                Field laser105 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser105.setCount(1);
                laser105.setOrientations(List.of(Orientation.BOTTOM));
                Field laser105n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser105n2.setCount(1);
                laser105n2.setOrientations(List.of(Orientation.TOP));
                map[10][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), laser105, laser105n2};

                Field conveyor106 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor106.setSpeed(2);
                conveyor106.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                Field laser106 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser106.setCount(1);
                laser106.setOrientations(List.of(Orientation.BOTTOM));
                Field laser106n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser106n2.setCount(1);
                laser106n2.setOrientations(List.of(Orientation.TOP));
                map[10][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        conveyor106, laser106, laser106n2};


                Field laser107 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser107.setCount(1);
                laser107.setOrientations(List.of(Orientation.TOP));
                Field wall107 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall107.setOrientations(List.of(Orientation.BOTTOM));
                Field check107 = new Field(FieldType.CHECK_POINT, BoardType.FOUR_A);
                check107.setCount(3);
                Field laser107n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser107n2.setCount(1);
                laser107n2.setOrientations(List.of(Orientation.BOTTOM));
                map[10][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        laser107, wall107, laser107n2, check107};

                map[10][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[10][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                // Initializing column 12/13

                Field laser110 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser110.setCount(1);
                laser110.setOrientations(List.of(Orientation.LEFT));
                Field wall110 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall110.setOrientations(List.of(Orientation.RIGHT));
                Field laser110n2 = new Field(FieldType.LASER, BoardType.FOUR_A);
                laser110n2.setCount(1);
                laser110n2.setOrientations(List.of(Orientation.RIGHT));
                map[11][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A),
                        laser110, wall110, laser110n2};

                Field conveyor111 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor111.setSpeed(2);
                conveyor111.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[11][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor111};

                Field conveyor112 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor112.setSpeed(2);
                conveyor112.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[11][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor112};

                Field conveyor113 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor113.setSpeed(2);
                conveyor113.setOrientations(List.of(Orientation.LEFT, Orientation.TOP));
                map[11][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor113};

                Field energy114 = new Field(FieldType.ENERGY_SPACE, BoardType.FOUR_A);
                energy114.setCount(1);
                map[11][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), energy114};

                map[11][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                Field conveyor116 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor116.setSpeed(2);
                conveyor116.setOrientations(List.of(Orientation.LEFT, Orientation.BOTTOM));
                map[11][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor116};

                Field conveyor117 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor117.setSpeed(2);
                conveyor117.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[11][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor117};

                Field conveyor118 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor118.setSpeed(2);
                conveyor118.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[11][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor118};

                Field conveyor119 = new Field(FieldType.CONVEYOR_BELT, BoardType.FOUR_A);
                conveyor119.setSpeed(2);
                conveyor119.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[11][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), conveyor119};

                // Initializing column 13/13

                map[12][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[12][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[12][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[12][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};

                Field wall124 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall124.setOrientations(List.of(Orientation.TOP));
                map[12][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), wall124};

                Field wall125 = new Field(FieldType.WALL, BoardType.FOUR_A);
                wall125.setOrientations(List.of(Orientation.BOTTOM));
                map[12][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A), wall125};

                map[12][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[12][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[12][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
                map[12][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.FOUR_A)};
            }

            case TWISTER -> {
                // Initializing column 1/13
                map[0][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), new Field(FieldType.START_POINT, BoardType.START_A)};
                Field antenna = new Field(FieldType.ANTENNA, BoardType.START_A);
                antenna.setOrientations(List.of(Orientation.RIGHT));
                map[0][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), antenna};
                map[0][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), new Field(FieldType.START_POINT, BoardType.START_A)};
                Field restart = new Field(FieldType.RESTART_POINT, BoardType.START_A);
                restart.setOrientations(List.of(Orientation.RIGHT));
                map[0][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), restart};
                map[0][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[0][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                // Initializing column 2/13
                map[1][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[1][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), new Field(FieldType.START_POINT, BoardType.START_A)};
                Field wallTop = new Field(FieldType.WALL, BoardType.START_A);
                wallTop.setOrientations(List.of(Orientation.TOP));
                map[1][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wallTop};
                map[1][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[1][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), new Field(FieldType.START_POINT, BoardType.START_A)};
                map[1][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), new Field(FieldType.START_POINT, BoardType.START_A)};
                map[1][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                Field wallBottom = new Field(FieldType.WALL, BoardType.START_A);
                wallBottom.setOrientations(List.of(Orientation.BOTTOM));
                map[1][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wallBottom};
                map[1][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), new Field(FieldType.START_POINT, BoardType.START_A)};
                map[1][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};

                // Initializing column 3/13
                Field conveyor1 = new Field(FieldType.CONVEYOR_BELT, BoardType.START_A);
                conveyor1.setSpeed(1);
                conveyor1.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[2][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), conveyor1};
                map[2][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[2][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[2][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                Field wallRight1 = new Field(FieldType.WALL, BoardType.START_A);
                wallRight1.setOrientations(List.of(Orientation.RIGHT));
                map[2][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wallRight1};
                Field wallRight2 = new Field(FieldType.WALL, BoardType.START_A);
                wallRight2.setOrientations(List.of(Orientation.RIGHT));
                map[2][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), wallRight2};
                map[2][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[2][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                map[2][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A)};
                Field conveyor2 = new Field(FieldType.CONVEYOR_BELT, BoardType.START_A);
                conveyor2.setSpeed(1);
                conveyor2.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[2][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.START_A), conveyor2};

                // Initializing column 4/13
                map[3][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[3][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[3][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[3][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                Field laser43 = new Field(FieldType.LASER, BoardType.SIX_B);
                laser43.setCount(1);
                laser43.setOrientations(List.of(Orientation.BOTTOM));
                Field wall43 = new Field(FieldType.WALL, BoardType.SIX_B);
                wall43.setOrientations(List.of(Orientation.TOP));
                map[3][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), laser43, wall43};
                Field wall53 = new Field(FieldType.WALL, BoardType.SIX_B);
                wall53.setOrientations(List.of(Orientation.BOTTOM));
                Field laser35 = new Field(FieldType.LASER, BoardType.SIX_B);
                laser35.setCount(1);
                laser35.setOrientations(List.of(Orientation.BOTTOM));
                map[3][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), wall53, laser35};
                map[3][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[3][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[3][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[3][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};

                // Initializing column 5/13
                map[4][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                Field conveyor14 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor14.setSpeed(2);
                conveyor14.setOrientations(List.of(Orientation.RIGHT, Orientation.BOTTOM));
                map[4][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor14};
                Field conveyor24 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor24.setSpeed(2);
                conveyor24.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[4][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor24};
                Field conveyor34 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor34.setSpeed(2);
                conveyor34.setOrientations(List.of(Orientation.TOP, Orientation.RIGHT));
                map[4][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor34};
                map[4][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[4][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                Field conveyor64 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor64.setSpeed(2);
                conveyor64.setOrientations(List.of(Orientation.RIGHT, Orientation.BOTTOM));
                map[4][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor64};
                Field conveyor74 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor74.setSpeed(2);
                conveyor74.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[4][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor74};
                Field conveyor84 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor84.setSpeed(2);
                conveyor84.setOrientations(List.of(Orientation.TOP, Orientation.RIGHT));
                map[4][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor84};
                map[4][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};

                // Initializing column 6/13
                map[5][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                Field conveyor15 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor15.setSpeed(2);
                conveyor15.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[5][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor15};
                Field energy25 = new Field(FieldType.ENERGY_SPACE, BoardType.SIX_B);
                energy25.setCount(1);
                map[5][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), energy25};
                Field conveyor35 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor35.setSpeed(2);
                conveyor35.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                Field checkpoint35 = new Field(FieldType.CHECK_POINT, BoardType.SIX_B);
                checkpoint35.setCount(3);
                map[5][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor35, checkpoint35};
                map[5][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[5][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                Field conveyor65 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor65.setSpeed(2);
                conveyor65.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[5][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor65};
                Field energy75 = new Field(FieldType.ENERGY_SPACE, BoardType.SIX_B);
                energy75.setCount(1);
                map[5][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), energy75};
                Field conveyor85 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor85.setSpeed(2);
                conveyor85.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[5][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor85};
                map[5][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};

                // Initializing column 7/13
                map[6][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                Field conveyor16 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor16.setSpeed(2);
                conveyor16.setOrientations(List.of(Orientation.BOTTOM, Orientation.LEFT));
                map[6][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor16};
                Field conveyor26 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor26.setSpeed(2);
                conveyor26.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[6][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor26};
                Field conveyor36 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor36.setSpeed(2);
                conveyor36.setOrientations(List.of(Orientation.LEFT, Orientation.TOP));
                map[6][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor36};
                map[6][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[6][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                Field conveyor66 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor66.setSpeed(2);
                conveyor66.setOrientations(List.of(Orientation.BOTTOM, Orientation.LEFT));
                map[6][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor66};
                Field conveyor76 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor76.setSpeed(2);
                conveyor76.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                Field checkpoint76 = new Field(FieldType.CHECK_POINT, BoardType.SIX_B);
                checkpoint76.setCount(2);
                map[6][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor76, checkpoint76};
                Field conveyor86 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor86.setSpeed(2);
                conveyor86.setOrientations(List.of(Orientation.LEFT, Orientation.TOP));
                map[6][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor86};
                map[6][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};

                // Initializing column 8/13
                Field wall70 = new Field(FieldType.WALL, BoardType.SIX_B);
                wall70.setOrientations(List.of(Orientation.LEFT));
                Field laser70 = new Field(FieldType.LASER, BoardType.SIX_B);
                laser70.setCount(1);
                laser70.setOrientations(List.of(Orientation.LEFT));
                map[7][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), wall70, laser70};

                map[7][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[7][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[7][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};

                Field wall74 = new Field(FieldType.WALL, BoardType.SIX_B);
                wall74.setOrientations(List.of(Orientation.BOTTOM));
                Field energy74 = new Field(FieldType.ENERGY_SPACE, BoardType.SIX_B);
                energy74.setCount(1);
                map[7][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), energy74, wall74};

                Field wall75 = new Field(FieldType.WALL, BoardType.SIX_B);
                wall75.setOrientations(List.of(Orientation.RIGHT));
                map[7][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), wall75};

                map[7][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[7][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[7][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};

                Field wall79 = new Field(FieldType.WALL, BoardType.SIX_B);
                wall79.setOrientations(List.of(Orientation.LEFT));
                Field laser79 = new Field(FieldType.LASER, BoardType.SIX_B);
                laser79.setCount(1);
                laser79.setOrientations(List.of(Orientation.RIGHT));
                map[7][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), wall79, laser79};

                // Initializing column 9/13

                Field wall80 = new Field(FieldType.WALL, BoardType.SIX_B);
                wall80.setOrientations(List.of(Orientation.RIGHT));
                Field laser80 = new Field(FieldType.LASER, BoardType.SIX_B);
                laser80.setCount(1);
                laser80.setOrientations(List.of(Orientation.LEFT));
                map[8][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), wall80, laser80};

                map[8][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[8][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[8][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};

                Field wall84 = new Field(FieldType.WALL, BoardType.SIX_B);
                wall84.setOrientations(List.of(Orientation.LEFT));
                map[8][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), wall84};

                Field wall85 = new Field(FieldType.WALL, BoardType.SIX_B);
                wall85.setOrientations(List.of(Orientation.TOP));
                Field energy85 = new Field(FieldType.ENERGY_SPACE, BoardType.SIX_B);
                energy85.setCount(1);
                map[8][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), energy85, wall85};

                map[8][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[8][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[8][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};

                Field wall89 = new Field(FieldType.WALL, BoardType.SIX_B);
                wall89.setOrientations(List.of(Orientation.RIGHT));
                Field laser89 = new Field(FieldType.LASER, BoardType.SIX_B);
                laser89.setCount(1);
                laser89.setOrientations(List.of(Orientation.RIGHT));
                map[8][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), wall89, laser89};

                // Initializing column 10/13

                map[9][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};

                Field conveyor91 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor91.setSpeed(2);
                conveyor91.setOrientations(List.of(Orientation.RIGHT, Orientation.BOTTOM));
                map[9][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor91};

                Field conveyor92 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor92.setSpeed(2);
                conveyor92.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                map[9][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor92};

                Field conveyor93 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor93.setSpeed(2);
                conveyor93.setOrientations(List.of(Orientation.TOP, Orientation.RIGHT));
                map[9][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor93};

                map[9][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[9][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};

                Field conveyor96 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor96.setSpeed(2);
                conveyor96.setOrientations(List.of(Orientation.RIGHT, Orientation.BOTTOM));
                map[9][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor96};

                Field conveyor97 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor97.setSpeed(2);
                conveyor97.setOrientations(List.of(Orientation.TOP, Orientation.BOTTOM));
                Field checkpoint97 = new Field(FieldType.CHECK_POINT, BoardType.SIX_B);
                checkpoint97.setCount(4);
                map[9][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor97, checkpoint97};

                Field conveyor98 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor98.setSpeed(2);
                conveyor98.setOrientations(List.of(Orientation.TOP, Orientation.RIGHT));
                map[9][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor98};

                map[9][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};

                // Initializing column 11/13
                map[10][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                Field conveyor18 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor18.setSpeed(2);
                conveyor18.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                Field checkpoint18 = new Field(FieldType.CHECK_POINT, BoardType.SIX_B);
                checkpoint18.setCount(1);
                map[10][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor18, checkpoint18};
                Field energy28 = new Field(FieldType.ENERGY_SPACE, BoardType.SIX_B);
                energy28.setCount(1);
                map[10][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), energy28};
                Field conveyor38 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor38.setSpeed(2);
                conveyor38.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[10][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor38};
                map[10][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[10][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                Field conveyor68 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor68.setSpeed(2);
                conveyor68.setOrientations(List.of(Orientation.RIGHT, Orientation.LEFT));
                map[10][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor68};
                Field energy78 = new Field(FieldType.ENERGY_SPACE, BoardType.SIX_B);
                energy78.setCount(1);
                map[10][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), energy78};
                Field conveyor88 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor88.setSpeed(2);
                conveyor88.setOrientations(List.of(Orientation.LEFT, Orientation.RIGHT));
                map[10][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor88};
                map[10][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};

                // Initializing column 12/13
                map[11][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                Field conveyor19 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor19.setSpeed(2);
                conveyor19.setOrientations(List.of(Orientation.BOTTOM, Orientation.LEFT));
                map[11][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor19};
                Field conveyor29 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor29.setSpeed(2);
                conveyor29.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));
                map[11][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor29};
                Field conveyor39 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor39.setSpeed(2);
                conveyor39.setOrientations(List.of(Orientation.LEFT, Orientation.TOP));
                map[11][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor39};
                map[11][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[11][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                Field conveyor69 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor69.setSpeed(2);
                conveyor69.setOrientations(List.of(Orientation.BOTTOM, Orientation.LEFT));
                map[11][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor69};
                Field conveyor79 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor79.setSpeed(2);
                conveyor79.setOrientations(List.of(Orientation.BOTTOM, Orientation.TOP));

                map[11][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor79};
                Field conveyor89 = new Field(FieldType.CONVEYOR_BELT, BoardType.SIX_B);
                conveyor89.setSpeed(2);
                conveyor89.setOrientations(List.of(Orientation.LEFT, Orientation.TOP));
                map[11][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), conveyor89};
                map[11][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};

                // Initializing column 13/13

                map[12][0] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[12][1] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[12][2] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[12][3] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};

                Field wall104 = new Field(FieldType.WALL, BoardType.SIX_B);
                wall104.setOrientations(List.of(Orientation.TOP));
                Field laser104 = new Field(FieldType.LASER, BoardType.SIX_B);
                laser104.setCount(1);
                laser104.setOrientations(List.of(Orientation.TOP));
                map[12][4] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), wall104, laser104};

                Field wall105 = new Field(FieldType.WALL, BoardType.SIX_B);
                wall105.setOrientations(List.of(Orientation.BOTTOM));
                Field laser105 = new Field(FieldType.LASER, BoardType.SIX_B);
                laser105.setCount(1);
                laser105.setOrientations(List.of(Orientation.TOP));
                map[12][5] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B), wall105, laser105};

                map[12][6] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[12][7] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[12][8] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
                map[12][9] = new Field[]{new Field(FieldType.EMPTY, BoardType.SIX_B)};
            }

        }
        return map;
    }
}
