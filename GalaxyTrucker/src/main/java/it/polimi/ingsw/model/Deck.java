package it.polimi.ingsw.model;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import it.polimi.ingsw.App;
import it.polimi.ingsw.model.adventurecards.*;
import it.polimi.ingsw.enums.GoodColour;
import it.polimi.ingsw.enums.Orientation;

import java.io.*;
import java.util.ArrayList;

public class Deck implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private ArrayList<AdventureCard> cards;

    public Deck() {
        cards = new ArrayList<>();
    }

    /**
     * Create the cards of the given level and add them to the cards
     */

    public void init(int level) {
        Gson gson = new Gson();
        try {
            InputStream inputStream = App.class.getResourceAsStream("/adventureCards.json");
            assert inputStream != null;
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
            BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
            JsonObject jsonObject = gson.fromJson(bufferedReader, JsonObject.class);
            JsonArray jsonArray = jsonObject.get("AdventureCards").getAsJsonArray();

            ArrayList<Good> goods = new ArrayList<>();
            JsonArray jsonArrayGoods;
            JsonArray jsonArrayMeteors;
            JsonObject jsonObjectMeteor;
            JsonObject singleJObject;
            ArrayList<CannonFire> attacks = new ArrayList<>();
            JsonArray jsonArrayAttacks;
            JsonArray jsonArrayChecks;
            JsonArray jsonArrayPenalties;

            for (int i = 0; i < jsonArray.size(); i++) {
                singleJObject = jsonArray.get(i).getAsJsonObject();
                if (singleJObject.get("level").getAsInt() == level) {
                    switch (singleJObject.get("name").getAsString()) {
                        case "AbandonedShip":
                            cards.add(new AbandonedShip(singleJObject.get("flyDays").getAsInt(), singleJObject.get("level").getAsInt(), singleJObject.get("lostMembers").getAsInt(), singleJObject.get("cosmicCredits").getAsInt(), singleJObject.get("frontPath").getAsString(), singleJObject.get("backPath").getAsString()));
                            break;
                        case "AbandonedStation":
                            goods = new ArrayList<>();
                            jsonArrayGoods = singleJObject.get("goods").getAsJsonArray();
                            for (int j = 0; j < jsonArrayGoods.size(); j++) {
                                goods.add(new Good(GoodColour.valueOf(jsonArrayGoods.get(j).getAsString())));
                            }
                            cards.add(new AbandonedStation(singleJObject.get("flyDays").getAsInt(), singleJObject.get("level").getAsInt(), singleJObject.get("lostMembers").getAsInt(), goods, singleJObject.get("frontPath").getAsString(), singleJObject.get("backPath").getAsString()));
                            break;
                        case "CombatZone":
                            attacks = new ArrayList<>();
                            jsonArrayAttacks = singleJObject.get("attacks").getAsJsonArray();
                            jsonArrayChecks = singleJObject.get("checks").getAsJsonArray();
                            jsonArrayPenalties = singleJObject.get("penalties").getAsJsonArray();
                            ArrayList<String> checks = new ArrayList<>();
                            ArrayList<String> penalties = new ArrayList<>();
                            for (int j = 0; j < jsonArrayChecks.size(); j++) {
                                JsonObject singleCheck = jsonArrayChecks.get(j).getAsJsonObject();
                                checks.add(singleCheck.get("type").getAsString());
                                JsonObject singlePenalty = jsonArrayPenalties.get(j).getAsJsonObject();
                                penalties.add(singlePenalty.get("type").getAsString());
                            }
                            for (int j = 0; j < jsonArrayAttacks.size(); j++) {
                                JsonObject singleAttack = jsonArrayAttacks.get(j).getAsJsonObject();
                                attacks.add(new CannonFire(singleAttack.get("isBig").getAsInt(), Orientation.valueOf(singleAttack.get("orientation").getAsString())));
                            }
                            cards.add(new CombatZone(singleJObject.get("level").getAsInt(), singleJObject.get("lostFlyDays").getAsInt()
                                    , singleJObject.get("lostMembers").getAsInt(), singleJObject.get("lostGoods").getAsInt()
                                    , checks, penalties, singleJObject.get("frontPath").getAsString()
                                    , singleJObject.get("backPath").getAsString(), attacks));
                            break;
                        case "Epidemic":
                            cards.add(new Epidemic(singleJObject.get("level").getAsInt(), singleJObject.get("frontPath").getAsString(), singleJObject.get("backPath").getAsString()));
                            break;
                        case "MeteorSwarm":
                            jsonArrayMeteors = singleJObject.get("meteors").getAsJsonArray();
                            ArrayList<Meteor> meteors = new ArrayList<>();
                            for (int j = 0; j < jsonArrayMeteors.size(); j++) {
                                jsonObjectMeteor = jsonArrayMeteors.get(j).getAsJsonObject();
                                meteors.add(new Meteor(jsonObjectMeteor.get("size").getAsInt(), Orientation.valueOf(jsonObjectMeteor.get("orientation").getAsString())));
                            }
                            cards.add(new MeteorSwarm(singleJObject.get("level").getAsInt(), meteors, singleJObject.get("frontPath").getAsString(), singleJObject.get("backPath").getAsString()));
                            break;
                        case "OpenSpace":
                            cards.add(new OpenSpace(singleJObject.get("level").getAsInt(), singleJObject.get("frontPath").getAsString(), singleJObject.get("backPath").getAsString()));
                            break;
                        case "Pirates":
                            attacks = new ArrayList<>();
                            jsonArrayAttacks = singleJObject.get("attacks").getAsJsonArray();
                            for (int j = 0; j < jsonArrayAttacks.size(); j++) {
                                attacks.add(new CannonFire(jsonArrayAttacks.get(j).getAsInt(), Orientation.valueOf(singleJObject.get("attackOrientation").getAsString())));
                            }
                            cards.add(new Pirates(singleJObject.get("level").getAsInt(), singleJObject.get("flyDays").getAsInt(), singleJObject.get("cosmicCredits").getAsInt(), singleJObject.get("attackValue").getAsInt(), attacks, singleJObject.get("frontPath").getAsString(), singleJObject.get("backPath").getAsString()));
                            break;
                        case "Planets":
                            JsonArray jsonArrayPlanets = singleJObject.get("planets").getAsJsonArray();
                            ArrayList<Good>[] planets = (ArrayList<Good>[]) new ArrayList[jsonArrayPlanets.size()];
                            for (int j = 0; j < jsonArrayPlanets.size(); j++) {
                                JsonArray jsonArrayPlanet = jsonArrayPlanets.get(j).getAsJsonArray();
                                planets[j] = new ArrayList();
                                for (int k = 0; k < jsonArrayPlanet.size(); k++) {
                                    planets[j].add(new Good(GoodColour.valueOf(jsonArrayPlanet.get(k).getAsString())));
                                }
                            }
                            cards.add(new Planets(singleJObject.get("level").getAsInt(), singleJObject.get("flyDays").getAsInt(), planets, singleJObject.get("frontPath").getAsString(), singleJObject.get("backPath").getAsString()));
                            break;
                        case "Slavers":
                            cards.add(new Slavers(singleJObject.get("level").getAsInt(), singleJObject.get("flyDays").getAsInt(), singleJObject.get("attackValue").getAsInt(), singleJObject.get("lostMembers").getAsInt(), singleJObject.get("cosmicCredits").getAsInt(), singleJObject.get("frontPath").getAsString(), singleJObject.get("backPath").getAsString()));
                            break;
                        case "Smugglers":
                            goods = new ArrayList<>();
                            jsonArrayGoods = singleJObject.get("goods").getAsJsonArray();
                            for (int j = 0; j < jsonArrayGoods.size(); j++) {
                                goods.add(new Good(GoodColour.valueOf(jsonArrayGoods.get(j).getAsString())));
                            }
                            cards.add(new Smugglers(singleJObject.get("level").getAsInt(), singleJObject.get("flyDays").getAsInt(), singleJObject.get("lostGoods").getAsInt(), goods, singleJObject.get("frontPath").getAsString(), singleJObject.get("backPath").getAsString(), singleJObject.get("attackValue").getAsInt()));
                            break;
                        case "Stardust":
                            cards.add(new Stardust(singleJObject.get("level").getAsInt(), singleJObject.get("flyDays").getAsInt(), singleJObject.get("frontPath").getAsString(), singleJObject.get("backPath").getAsString()));
                            break;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error in reading adventureCards.json");
        }
    }

    /**
     * Add a card to the list
     *
     * @param card new card
     */
    public void addCard(AdventureCard card) {
        cards.add(card);
    }

    /**
     * Setter for cards
     *
     * @param cards new list of cards
     */
    public void setCards(ArrayList<AdventureCard> cards) {
        this.cards = cards;
    }

    /**
     * Removes and returns the first card in the list
     */
    public AdventureCard drawCard() {
        if(!cards.isEmpty())
            return cards.removeFirst();
        else return null;
    }

    /**
     * Returns the list of all cards
     */
    public ArrayList<AdventureCard> getCards() {
        return cards;
    }
}
