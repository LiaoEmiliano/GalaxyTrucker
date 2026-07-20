package it.polimi.ingsw.controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import it.polimi.ingsw.App;
import it.polimi.ingsw.model.*;
import it.polimi.ingsw.model.adventurecards.*;
import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.visitors.ShipStatsVisitor;
import it.polimi.ingsw.enums.GoodColour;
import it.polimi.ingsw.enums.Orientation;

import java.io.*;
import java.util.*;
import java.util.Collections;
import java.util.List;

/**
 * Class GameController, which manages all changes of the game model.
 */
public class GameController implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final Game game;
    private final int level;
    private final ComponentSet allComponents = new ComponentSet();
    private final ArrayList<AdventureCard> beginLevelCards = new ArrayList<>();
    private final ArrayList<AdventureCard> firstLevelCards = new ArrayList<>();
    private final ArrayList<AdventureCard> secondLevelCards = new ArrayList<>();
    private final long[] hourglass = {0, 0};
    private int maxStep;
    private Deck testCards = new Deck();

    /**
     * Constructor of the class, it will be called when the game is started,
     * it calls automatically initialization methods.
     *
     * @param nicknames nicknames of players, used by the model to create relative avatars
     * @param level     The level of the flight: Newbie travel = 0, Normal travel = 2, possible to add level 1
     */
    public GameController(ArrayList<String> nicknames, int level) {
        this.level = level;
        this.game = new Game(nicknames, level);
        allComponents.init(level);
        loadCardsByLevel(beginLevelCards, 0);
        loadCardsByLevel(firstLevelCards, 1);
        loadCardsByLevel(secondLevelCards, 2);
    }

    /**
     * Initialization of the game model, it does basically the following things:\n
     * 1.&nbsp Shuffle the decks and the component pool and set it as the component pool of the game model\n
     * 2.&nbsp Merge the decks to generate a final deck to use in travel phase\n
     * 3.&nbsp Define the max hourglass reverting count based on level.
     */

    public void initializeGame() {
        this.allComponents.shuffle();
        this.game.setComponents(allComponents);

        Collections.shuffle(beginLevelCards);
        Collections.shuffle(firstLevelCards);
        Collections.shuffle(secondLevelCards);

        prepareDecks();

        mergeDecks();

        if (this.level == 0) {
            this.maxStep = 0;
        } else if (this.level == 2) {
            this.maxStep = 3;
        }
    }

    /**
     * Used for hourglass flip request check.
     *
     * @return the max possible hourglass flips
     */
    public int getMaxHourglassSteps() {
        return maxStep;
    }

    /**
     * Build the decks used for the game from the original adventure cards set.
     */
    public void prepareDecks() {
        if (this.level == 0) {
            for (int i = 0; i < 3; i++) {
                Deck deck = new Deck();
                deck.addCard(beginLevelCards.removeFirst());
                deck.addCard(beginLevelCards.removeFirst());
                game.addVisibleDeck(deck);
            }
            Deck deck = new Deck();
            deck.addCard(beginLevelCards.removeFirst());
            deck.addCard(beginLevelCards.removeFirst());
            game.setInvisibleDeck(deck);
        } else {
            for (int i = 0; i < 3; i++) {
                Deck deck = new Deck();
                if(secondLevelCards.getFirst().getName().equalsIgnoreCase("OpenSpace")){
                    secondLevelCards.removeFirst();
                }
                if(secondLevelCards.getFirst().getName().equalsIgnoreCase("CombatZone")){
                    secondLevelCards.removeFirst();
                }
                deck.addCard(secondLevelCards.removeFirst());
                deck.addCard(secondLevelCards.removeFirst());
                deck.addCard(firstLevelCards.removeFirst());
                game.addVisibleDeck(deck);
            }
            Deck deck = new Deck();
            deck.addCard(secondLevelCards.removeFirst());
            deck.addCard(secondLevelCards.removeFirst());
            deck.addCard(firstLevelCards.removeFirst());
            game.setInvisibleDeck(deck);
        }
    }


    /**
     * Method used for tests, add a player to the game model.
     */
    public void addPlayer(Player playerToAdd) {
        game.addPlayer(playerToAdd);
    }

    /**
     * Searches the player with a given nickname.
     *
     * @param nickname nickname to find
     * @return the player with the given nickname
     */
    public synchronized Player getPlayerByNickname(String nickname) {
        Player player = null;
        for (Player p : game.getPlayers()) {
            if (p.getNickname().equals(nickname)) {
                player = p;
                break;
            }
        }
        return player;
    }

    /**
     * Getter for gamePhase field, not used anyway.
     *
     * @return the current gamePhase field
     */
    public int getGamePhase() {
        return game.getGamePhase();
    }


    /**
     * Setter for gamePhase field.
     *
     * @param gamePhase the new game phase to update
     */
    public void setGamePhase(int gamePhase) {
        game.setGamePhase(gamePhase);
    }


    /**
     * Getter for players' avatars.
     *
     * @return players' avatars
     */
    public ArrayList<Player> getPlayers() {
        return game.getPlayers();
    }

    /**
     * Searches the shipboard of the player with a given nickname.
     *
     * @param nickname nickname to find
     * @return the shipboard with the given nickname
     */
    public synchronized Shipboard getShipboardByNickname(String nickname) {
        return this.getPlayerByNickname(nickname).getShipboard();
    }

    /**
     * Method used in travel phase, draw the first adventure card from the deck.
     *
     * @return the drawn card
     */
    public synchronized AdventureCard drawCard() {
        return game.getFinalDeck().drawCard();
//        return testCard;
//        Good good1 = new Good(GoodColour.Yellow);
//        Good good2 = new Good(GoodColour.Yellow);
//        Good good3 = new Good(GoodColour.Yellow);
//        Good good4 = new Good(GoodColour.Yellow);
//        ArrayList<Good> goods = new ArrayList<>();
//        goods.add(good1);
//        goods.add(good2);
//        goods.add(good3);
//        goods.add(good4);
//        return new Smugglers(2,1,3, goods,"/adventurecards/GT-cards_I_IT_012.jpg" , "/adventurecards/GT-cards_I_IT_0121.jpg",0);
    }

    /**
     * Getter for the component pool of the game.
     *
     * @return the component pool
     */
    public synchronized ComponentSet getComponentSet() {
        return game.getComponentSet();
    }

    /**
     * Getter for revealed components, i.e. components which have been drawn and returned to the component pool.
     *
     * @return List of the revealed components
     */
    public synchronized ArrayList<Component> getRevealedComponents() {
        return game.getComponentSet().getRevealedComponents();
    }

    /**
     * Update the player saved in game model, used in case the lobbyHandler made some changes
     * during the game process.
     *
     * @param player player to update
     */
    public synchronized void updatePlayer(Player player) {
        for (int i = 0; i < game.getPlayers().size(); i++) {
            if (game.getPlayers().get(i).getNickname().equals(player.getNickname())) {
                game.updatePlayer(i, player);
            }
        }
    }

    /**
     * Loads the adventure cards of a given level.
     *
     * @param cards the ArrayList where the cards should be saved in
     * @param level the level of the travel
     */
    public void loadCardsByLevel(ArrayList<AdventureCard> cards, int level) {
        Gson gson = new Gson();
        try {
            // Reads the json file
            InputStream inputStream = App.class.getResourceAsStream("/adventureCards.json");
            assert inputStream != null;
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
            BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
            JsonObject jsonObject = gson.fromJson(bufferedReader, JsonObject.class);
            JsonArray jsonArray = jsonObject.get("AdventureCards").getAsJsonArray();

            // Useful variables
            ArrayList<Good> goods = new ArrayList<>();
            JsonArray jsonArrayGoods;
            JsonArray jsonArrayMeteors;
            JsonObject jsonObjectMeteor;
            JsonObject singleJObject;
            ArrayList<CannonFire> attacks = new ArrayList<>();
            JsonArray jsonArrayAttacks;
            JsonArray jsonArrayChecks;
            JsonArray jsonArrayPenalties;

            // Loads the adventure cards one by one, saving the relative image path too
            for (int i = 0; i < jsonArray.size(); i++) {
                singleJObject = jsonArray.get(i).getAsJsonObject();
                if (singleJObject.get("level").getAsInt() == level) {
                    switch (singleJObject.get("name").getAsString()) {
                        case "AbandonedShip":
                            cards.add(new AbandonedShip(singleJObject.get("flyDays").getAsInt(), singleJObject.get("level").getAsInt(), singleJObject.get("lostMembers").getAsInt(), singleJObject.get("cosmicCredits").getAsInt(), singleJObject.get("frontPath").getAsString(), singleJObject.get("backPath").getAsString()));
                            break;
                        case "AbandonedStation":
                            //Read goods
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
                            //Read meteors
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
                            //Read goods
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
     * Draws a component from the component pool.
     *
     * @return component which has been drawn
     */
    public synchronized Component drawComponent() {
        return game.drawComponent();
    }

    /**
     * Returns the component in hand to the revealed component pool.
     *
     * @param component the component which has to be returned
     * @return whether the component has been returned successfully
     */
    public synchronized boolean returnComponent(Component component) {
        return game.getComponentSet().returnComponent(component);
    }

    /**
     * Gets the entire component set (which may be different from the component pool of the travel).
     *
     * @return the entire component set
     */
    public ComponentSet getAllComponents() {
        return allComponents;
    }

    /**
     * Gets the three visible decks, used in construction phase, as they can't see the last deck.
     *
     * @return ArrayList formed by three visible decks
     */
    public ArrayList<Deck> getVisibleDecks() {
        return game.getVisibleDecks();
    }

    /**
     * Gets the invisible deck, used in construction phase.
     *
     * @return invisible deck
     */
    public Deck getInvisibleDeck() {
        return game.getInvisibleDeck();
    }

    /**
     * Merges the for decks to build the deck used in travel phase, i.e. the final deck,
     * it also shuffles the final deck just built.
     */
    public void mergeDecks() {
        ArrayList<AdventureCard> cards = new ArrayList<>();
        cards.addAll(game.getVisibleDecks().get(0).getCards());
        cards.addAll(game.getVisibleDecks().get(1).getCards());
        cards.addAll(game.getVisibleDecks().get(2).getCards());
        cards.addAll(game.getInvisibleDeck().getCards());
        do {
            if(cards.getFirst().getName().equals("Planets"))
                Collections.shuffle(cards);
        } while (cards.getFirst().getLevel() != game.getLevel());
        game.setFinalDeck(cards);
    }

    /**
     * Gets the coordinates of disconnected groups of a player's shipboard.
     *
     * @param nickname the nickname of the player
     * @return a list of groups containing the coordinates of components which are connected to each other
     */
    public List<List<int[]>> getConnectedGroupsByNickname(String nickname) {
        for (Player p : game.getPlayers()) {
            if (p.getNickname().equals(nickname)) {
                return p.getConnectedGroups();
            }
        }
        return null;
    }

    /**
     * Flips the hourglass, used in construction phase.
     */
    public void flipHourglass() {
        this.hourglass[0] = System.currentTimeMillis() / 1000;
        this.hourglass[1]++;
    }

    /**
     * Checks whether the hourglass is ready to be flipped.
     *
     * @return the status of the hourglass
     */
    public boolean isHourglassReady() {
        return getRemainingHourglassTime() <= 0;
    }

    /**
     * Gets how many times the hourglass has been flipped.
     *
     * @return flip count
     */
    public long getHourglassStep() {
        return hourglass[1];
    }

    /**
     * If the hourglass is in the final step, the player has to finish his construction first.
     *
     * @param finishedConstruction whether the player has finished his construction
     * @return flip permission
     */
    public boolean checkFlipPermission(boolean finishedConstruction) {
        return (getHourglassStep() < maxStep || finishedConstruction);
    }

    /**
     * Creates a new shipboard pasting from the old one only those contained in the param group.
     *
     * @param nickname the nickname of the player
     * @param group    the coordinates of all the components to be pasted
     */
    public void pasteShipboardByGroup(String nickname, List<int[]> group) {
        Player player = getPlayerByNickname(nickname);
        Component[][] space = player.getShipboard().getSpace();
        ShipStatsVisitor visitor = new ShipStatsVisitor();
        for (Component component : player.getShipboard().getReservedComponents()) {
            component.accept(visitor);
        }

        for (Component[] components : space) {
            for (Component component : components) {
                component.accept(visitor);
            }
        }
        int numComponentsBefore = visitor.getNumComponents();

        Shipboard shipboard = new Shipboard(player.getShipboard(), group);

        space = shipboard.getSpace();
        visitor = new ShipStatsVisitor();
        for (Component[] components : space) {
            for (Component component : components) {
                component.accept(visitor);
            }
        }

        int difference = visitor.getNumComponents() - numComponentsBefore;

        player.setShipboard(shipboard);
        player.setCosmicCredits(player.getCosmicCredits() + difference);
    }

    /**
     * Updates the action sequence based on player's fly days.
     */
    public void updateActionSequence() {
        game.updateActionSequence();
    }

    /**
     * Gets the game model.
     *
     * @return game model
     */
    public Game getGame() {
        return game;
    }

    /**
     * Gets the number of exposed connections in the shipboard.
     *
     * @param nickname the nickname of the given player
     * @return the number of exposed connections
     */
    public int getExposedConnectionsQuantity(String nickname) {
        Player player = getPlayerByNickname(nickname);
        return player.getShipboard().getExposedConnectionsQuantity();
    }

    /**
     * Returns remaining time in construction phase
     */
    public long getRemainingHourglassTime() {
        long remainingTime = (180 - (System.currentTimeMillis() / 1000 - hourglass[0]));
        if (remainingTime < 0) {
            remainingTime = 0;
        }
        return remainingTime;
    }

    /**
     * Setter for new hourglass step
     *
     * @param hourglassStep new status
     */
    public void setHourglassStep(long hourglassStep) {
        this.hourglass[1] = hourglassStep;
    }

    /**
     * Set the initial position of each player
     * The initial position is based on end construction order
     */
    public void setInitialPositions() {
        ArrayList<Player> players = game.getPlayers();

        game.movePlayer(players.get(0), 0, 0);

        if (level == 0) {
            for (int i = 1; i < players.size(); i++) {
                game.movePlayer(players.get(i), 17 - i, -1);
            }
        } else {
            game.movePlayer(players.get(1), 21, -1);
            for (int i = 2; i < players.size() - 1; i++) {
                game.movePlayer(players.get(i), 21 - i, -1);
            }
        }
    }

    /**
     * Change the player position.
     * If step>0 and new position is equals BOARD_SIZE-1 then completed laps+1
     * If step<0 and new position is equal  BOARD_SIZE-1 then completed laps-1
     */
    public void movePlayer(Player player, int steps) {
        int currentPosition = player.getPosition();
        Player[] occupiedPosition = game.getOccupiedPosition();
        occupiedPosition[currentPosition] = null;
        int lapsCompleted = 0;
        while (steps != 0) {
            int previousPosition = currentPosition;
            if (steps > 0) {
                currentPosition = (currentPosition + 1) % Game.BOARD_SIZE;
                if (previousPosition == Game.BOARD_SIZE - 1 && currentPosition == 0) {
                    lapsCompleted++;
                }
                if (occupiedPosition[currentPosition] == null) {
                    steps--;
                }
            } else {
                currentPosition = (currentPosition - 1 + Game.BOARD_SIZE) % Game.BOARD_SIZE;

                if (previousPosition == 0 && currentPosition == Game.BOARD_SIZE - 1) {
                    lapsCompleted--;
                }

                if (occupiedPosition[currentPosition] == null) {
                    steps++;
                }
            }
        }

        game.movePlayer(player, currentPosition, lapsCompleted);
    }

    /**
     * Returns list of not in flight players
     */
    public ArrayList<Player> getNotInFlightPlayers() {
        return game.getNotInFlightPlayers();
    }

    /**
     * Add a new player in notInFlight players list
     */
    public void addNotInFlightPlayer(Player player) {
        game.addNotInFlightPlayer(player);
    }

    /**
     * Returns if deck is empty
     */
    public boolean isDeckEmpty() {
        return game.getFinalDeck().getCards().isEmpty();
    }

    public void setPlayers(ArrayList<Player> players) {
        this.game.setPlayers(players);
    }

    public void calculatePlayerScore() {
        addPositionScore();
        addShipScore();
        for (Player p : getNotInFlightPlayers()) {
            p.sellGoods();
        }
    }

    private void addShipScore() {
        game.addShipScore();
    }

    private void addPositionScore() {
        game.adddPositionScore();
    }
}
