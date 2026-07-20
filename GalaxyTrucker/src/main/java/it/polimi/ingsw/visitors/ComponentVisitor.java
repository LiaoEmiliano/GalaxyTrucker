package it.polimi.ingsw.visitors;

import it.polimi.ingsw.model.components.*;

public interface ComponentVisitor {
    void visit(Cannon cannon);
    void visit(DoubleCannon doubleCannon);
    void visit(Engine engine);
    void visit(DoubleEngine doubleEngine);
    void visit(Cabin cabin);
    void visit(StartingCabin startingCabin);
    void visit(Storage storage);
    void visit(Battery battery);
    void visit(Shield shield);
    void visit(LifeSuppSys lifeSuppSys);
    void visit(Tube tube);
    void visit(Empty empty);
    void visit(UndefinedSpace undefinedSpace);
}
