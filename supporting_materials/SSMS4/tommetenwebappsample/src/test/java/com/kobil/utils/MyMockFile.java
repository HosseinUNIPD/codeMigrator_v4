package com.kobil.utils;

import java.io.File;

public class MyMockFile extends File {
    String pathName;

    public MyMockFile(String pathname) {
        super(pathname);
    }

    public boolean exists() {
        return false;
    }

    public String getParent() {
        return null;
    }

    public String getCanonicalPath() {
        return super.getPath();
    }
}

