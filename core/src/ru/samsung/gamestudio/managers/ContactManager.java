package ru.samsung.gamestudio.managers;

import com.badlogic.gdx.physics.box2d.*;
import ru.samsung.gamestudio.GameSettings;
import ru.samsung.gamestudio.objects.GameObject;
import ru.samsung.gamestudio.objects.ShipObject;
import ru.samsung.gamestudio.objects.TrashObject;

public class ContactManager {

    World world;

    public ContactManager(World world) {
        this.world = world;

        world.setContactListener(new ContactListener() {
            @Override
            public void beginContact(Contact contact) {

                Fixture fixA = contact.getFixtureA();
                Fixture fixB = contact.getFixtureB();

                int cDef = fixA.getFilterData().categoryBits;
                int cDef2 = fixB.getFilterData().categoryBits;

                GameObject objectA = (GameObject) fixA.getUserData();
                GameObject objectB = (GameObject) fixB.getUserData();

                boolean trashWithBullet = (cDef == GameSettings.TRASH_BIT && cDef2 == GameSettings.BULLET_BIT)
                        || (cDef2 == GameSettings.TRASH_BIT && cDef == GameSettings.BULLET_BIT);
                boolean trashWithShip = (cDef == GameSettings.TRASH_BIT && cDef2 == GameSettings.SHIP_BIT)
                        || (cDef2 == GameSettings.TRASH_BIT && cDef == GameSettings.SHIP_BIT);

                if (trashWithBullet) {
                    objectA.hit();
                    objectB.hit();
                } else if (trashWithShip) {
                    TrashObject trash = (TrashObject) (cDef == GameSettings.TRASH_BIT ? objectA : objectB);
                    ShipObject ship = (ShipObject) (cDef == GameSettings.SHIP_BIT ? objectA : objectB);

                    trash.hit();
                    if (trash.isSuperBoss()) {
                        ship.kill();
                    } else if (trash.isRedMiniBoss()) {
                        ship.takeDamage(2);
                    } else {
                        ship.hit();
                    }
                }
            }

            @Override
            public void endContact(Contact contact) {
            }

            @Override
            public void preSolve(Contact contact, Manifold oldManifold) {
            }

            @Override
            public void postSolve(Contact contact, ContactImpulse impulse) {
            }
        });

    }

}
