package com.pomelo.ynh.foundation.network;

import java.util.ArrayList;
import java.util.List;

public class DatapackClientCache {
    private static List<DatapackListResponsePacket.DatapackInfo> datapacks = new ArrayList<>();
    
    public static void setDatapacks(List<DatapackListResponsePacket.DatapackInfo> list) {
        datapacks = new ArrayList<>(list);
    }
    
    public static List<DatapackListResponsePacket.DatapackInfo> getDatapacks() {
        return new ArrayList<>(datapacks);
    }
}
