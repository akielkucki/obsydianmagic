package com.obsydian.gungens.libs;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.io.*;

public class LocationSerializer {

    public static byte[] locationToBytes(Location loc) throws IOException {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(bos)) {

            dos.writeUTF(loc.getWorld().getName());
            dos.writeDouble(loc.getX());
            dos.writeDouble(loc.getY());
            dos.writeDouble(loc.getZ());
            dos.writeFloat(loc.getYaw());
            dos.writeFloat(loc.getPitch());

            return bos.toByteArray();
        }
    }

    public static Location locationFromBytes(byte[] data) throws IOException {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(data);
             DataInputStream dis = new DataInputStream(bis)) {

            String worldName = dis.readUTF();
            World world = Bukkit.getWorld(worldName);
            if (world == null) throw new IOException("World not found: " + worldName);

            double x = dis.readDouble();
            double y = dis.readDouble();
            double z = dis.readDouble();
            float yaw = dis.readFloat();
            float pitch = dis.readFloat();

            return new Location(world, x, y, z, yaw, pitch);
        }
    }

    public static void writeLocationToFile(Location loc, File file) throws IOException {
        byte[] data = locationToBytes(loc);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(data);
        }
    }

    public static Location readLocationFromFile(File file) throws IOException {
        byte[] data;
        try (FileInputStream fis = new FileInputStream(file)) {
            data = fis.readAllBytes();
        }
        return locationFromBytes(data);
    }
}
