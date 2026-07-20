package it.polimi.ingsw.visitors;

import it.polimi.ingsw.model.Good;
import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.enums.AlienType;
import it.polimi.ingsw.enums.Orientation;

import java.util.ArrayList;

public class SpecialComponentVisitor implements ComponentVisitor {

    private final ArrayList<Cabin> cabins = new ArrayList<Cabin>();
    private final ArrayList<Storage> redStorages = new ArrayList<Storage>();
    private final ArrayList<Storage> otherStorages = new ArrayList<>();
    private final ArrayList<Battery> batteries = new ArrayList<>();
    private final ArrayList<Good> goods = new ArrayList<>();
    private final boolean[] isShieldPresent = {false, false, false, false};
    private final boolean[] alienPresent = {false, false};
    private final ArrayList<Cabin> alienCabins = new ArrayList<>();
    private int numHunman = 0;

    public ArrayList<Cabin> getCabins(){
        return cabins;
    }

    public ArrayList<Storage> getRedStorages(){
        return redStorages;
    }

    public ArrayList<Storage> getOtherStorages(){
        return otherStorages;
    }

    public ArrayList<Storage> getAllStorages(){
        ArrayList<Storage> storages = new ArrayList<>();
        storages.addAll(redStorages);
        storages.addAll(otherStorages);
        return storages;
    }

    public ArrayList<Good> getAllGoods(){
        return goods;
    }

    public ArrayList<Cabin> getAllAlienCabins(){
        return alienCabins;
    }

    public ArrayList<Battery> getBatteries(){
        return batteries;
    }

    public boolean isShieldPresent(Orientation orientation){
        return isShieldPresent[orientation.value];
    }

    public boolean isAlienPresent(AlienType alienType){
        return alienPresent[alienType.value];
    }

    public int getNumHunman(){
        return numHunman;
    }

    @Override
    public void visit(Cannon cannon) {

    }

    @Override
    public void visit(DoubleCannon doubleCannon) {

    }

    @Override
    public void visit(Engine engine) {

    }

    @Override
    public void visit(DoubleEngine doubleEngine) {

    }

    @Override
    public void visit(Cabin cabin) {
        cabins.add(cabin);
        if(cabin.isAlienPresent()){
            this.alienPresent[cabin.getAlienType().value] = true;
            this.alienCabins.add(cabin);
        }
        else{
            numHunman += cabin.getNumAstronauts();
        }
    }

    @Override
    public void visit(StartingCabin startingCabin) {
        cabins.add(startingCabin);
        numHunman += startingCabin.getNumAstronauts();
    }

    @Override
    public void visit(Storage storage) {
        goods.addAll(storage.getContents());

        if(storage.isRed())
            redStorages.add(storage);
        else
            otherStorages.add(storage);
    }

    @Override
    public void visit(Battery battery) {
        this.batteries.add(battery);
    }

    @Override
    public void visit(Shield shield) {
        this.isShieldPresent[shield.getOrientation().value] = true;
        this.isShieldPresent[shield.getOrientation().nextOrientation().value] = true;
    }

    @Override
    public void visit(LifeSuppSys lifeSuppSys) {

    }

    @Override
    public void visit(Tube tube) {

    }

    @Override
    public void visit(Empty empty) {

    }

    @Override
    public void visit(UndefinedSpace undefinedSpace) {

    }
}
