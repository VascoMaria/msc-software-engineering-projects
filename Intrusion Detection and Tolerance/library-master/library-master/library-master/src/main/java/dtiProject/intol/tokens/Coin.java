package dtiProject.intol.tokens;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public class Coin {

    private int id;
    private int owner;
    private float value;

    public Coin(int id, int owner, float value) {
        this.id = id;
        this.owner = owner;
        this.value = value;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOwner() {
        return owner;
    }

    public void setOwner(int owner) {
        this.owner = owner;
    }

    public double getValue() {
        return value;
    }

    public void setValue(float value) {
        this.value = value;
    }
    
}

