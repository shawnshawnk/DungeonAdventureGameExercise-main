package game;

import model.characters.Character;
import model.items.Item;
import model.items.Potion;
import model.exceptions.InvalidActionException;
import model.exceptions.ItemNotFoundException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Comparator;

/**
 * מערכת הקרב של המשחק.
 * משתמשת ב-Queue לניהול תור הפעולות.
 */
public class BattleSystem {
    
    private Character player;
    private Character enemy;
    private Queue<BattleAction> actionQueue;
    private ArrayList<String> battleLog;
    private boolean battleEnded;
    private Character winner;
    
    public BattleSystem(Character player, Character enemy) {
        this.player = player;
        this.enemy = enemy;
        this.actionQueue = new LinkedList<>();
        this.battleLog = new ArrayList<>();
        this.battleEnded = false;
        this.winner = null;
        
        logMessage("Battle started: " + player.getName() + " vs " + enemy.getName());
    }
    
    // ============================================================
    // TODO: ניהול תור פעולות (Queue Management)
    // ============================================================
    
    /**
     * TODO: מימוש queueAction
     * מוסיף פעולה לתור הפעולות.
     * 
     * @param action הפעולה להוספה
     * @throws InvalidActionException אם הקרב כבר הסתיים
     */
    public void queueAction(BattleAction action) throws InvalidActionException {
        if (battleEnded) {
            throw new InvalidActionException("queueAction","battle ended");
        }
        actionQueue.add(action);
    }
    
    /**
     * TODO: מימוש queuePlayerAction
     * יוצר ומוסיף פעולה של השחקן.
     * 
     * @param actionType סוג הפעולה
     * @throws InvalidActionException אם הקרב הסתיים
     */
    public void queuePlayerAction(BattleAction.ActionType actionType) 
            throws InvalidActionException {
        BattleAction action = new BattleAction(player, enemy, actionType);
        queueAction(action);
    }
    
    /**
     * TODO: מימוש queuePlayerItemAction
     * יוצר ומוסיף פעולה של שימוש בפריט.
     * 
     * @param itemName שם הפריט
     * @throws InvalidActionException אם הקרב הסתיים
     */
    public void queuePlayerItemAction(String itemName) throws InvalidActionException {
        BattleAction action = new BattleAction(player, enemy,
                BattleAction.ActionType.USE_ITEM, itemName);
        queueAction(action);
    }
    
    /**
     * TODO: מימוש generateEnemyAction
     * יוצר פעולה אקראית לאויב (AI פשוט).
     * - 60% התקפה רגילה
     * - 25% יכולת מיוחדת
     * - 15% הגנה
     * 
     * @return פעולת האויב
     */
    public BattleAction generateEnemyAction() {
        double random = Math.random();
        BattleAction.ActionType type;

        if (random < 0.60) {
            type = BattleAction.ActionType.ATTACK;
        } else if (random < 0.85) {
            type = BattleAction.ActionType.SPECIAL;
        } else {
            type = BattleAction.ActionType.DEFEND;
        }

        return new BattleAction(enemy, player, type);
    }
    
    /**
     * TODO: מימוש processNextAction
     * מבצע את הפעולה הבאה בתור.
     * 
     * @return תיאור מה קרה, או null אם התור ריק
     */
    public String processNextAction() {
        if (actionQueue.isEmpty() || battleEnded) {
            return null;
        }
        BattleAction action = actionQueue.poll();
        Character actor = action.getActor();
        Character target = action.getTarget();
        String resultMessage = action.toString();

        switch (action.getActionType()) {
            case ATTACK:
                int damage = executeAttack(actor, target);
                resultMessage += " dealing " + damage + " damage";
                break;
            case SPECIAL:
                executeSpecialAbility(actor, target);
                break;
            case USE_ITEM:
                try {
                    executeUseItem(actor, action.getItemName());
                } catch (ItemNotFoundException e) {
                    logMessage("Error: " + e.getMessage());
                }
                break;
            case DEFEND:
                executeDefend(actor);
                break;
            case FLEE:
                executeFlee(actor);
                break;
        }
        checkBattleEnd();

        logMessage(resultMessage);
        return resultMessage;
    }
    
    /**
     * TODO: מימוש processAllActions
     * מבצע את כל הפעולות בתור עד שהוא מתרוקן או שהקרב נגמר.
     * 
     * @return רשימה של כל התיאורים של מה שקרה
     */
    public ArrayList<String> processAllActions() {
        ArrayList<String> history = new ArrayList<>();
        while (!isQueueEmpty() && !battleEnded) {
            history.add(processNextAction());
        }
        return history;
    }
    
    // ============================================================
    // TODO: ביצוע פעולות (Action Execution)
    // ============================================================
    
    /**
     * TODO: מימוש executeAttack
     * מבצע התקפה רגילה.
     * 
     * @param attacker התוקף
     * @param defender המותקף
     * @return הנזק שנגרם
     */
    private int executeAttack(Character attacker, Character defender) {
        int damage = attacker.calculateAttackDamage();
        defender.takeDamage(damage);
        return damage;
    }
    
    /**
     * TODO: מימוש executeSpecialAbility
     * מבצע יכולת מיוחדת.
     * 
     * @param actor המבצע
     * @param target היעד
     * @return true אם הצליח
     */
    private boolean executeSpecialAbility(Character actor, Character target) {
        return actor.useSpecialAbility(target);
    }
    
    /**
     * TODO: מימוש executeUseItem
     * משתמש בפריט.
     * 
     * @param actor המשתמש
     * @param itemName שם הפריט
     * @return true אם הצליח
     * @throws ItemNotFoundException אם הפריט לא נמצא
     */
    private boolean executeUseItem(Character actor, String itemName) 
            throws ItemNotFoundException {
        Item found = null;

        for (Item i : actor.getInventory()) {
            if (i.getName().equals(itemName)) {
                found = i;
                break;
            }
        }

        if (found == null) {
            throw new ItemNotFoundException("Item " + itemName + " not found!");
        }

        if (found instanceof Potion) {
            Potion potion = (Potion) found;
            if (potion.use(actor)) {
                actor.pushRecentlyUsed(potion);
                return true;
            }
        }
        return false;
    }
    
    /**
     * TODO: מימוש executeDefend
     * מבצע פעולת הגנה - מפחית נזק בתור הבא ב-50%.
     * 
     * @param defender המגן
     */
    private void executeDefend(Character defender) {
        logMessage(defender.getName() + " takes a defensive stance!");
    }
    
    /**
     * TODO: מימוש executeFlee
     * מנסה לברוח מהקרב.
     * סיכוי הצלחה = 30% + (רמת שחקן - רמת אויב) * 5%
     * 
     * @param fleeing הבורח
     * @return true אם ההבריחה הצליחה
     */
    private boolean executeFlee(Character fleeing) {
        double chance = 0.30 + (player.getLevel() - enemy.getLevel()) * 0.05;

        if (Math.random() < chance) {
            battleEnded = true;
            winner = null;
            return true;
        }

        return false;
    }
    
    // ============================================================
    // TODO: בדיקת סיום קרב
    // ============================================================
    
    /**
     * TODO: מימוש checkBattleEnd
     * בודק אם הקרב הסתיים וקובע מנצח.
     */
    private void checkBattleEnd() {
        if (!player.isAlive()) {
            battleEnded = true;
            winner = enemy;
        } else if (!enemy.isAlive()) {
            battleEnded = true;
            winner = player;
        }
    }
    
    // ============================================================
    // TODO: מיון פעולות לפי עדיפות (שימוש במחלקה אנונימית)
    // ============================================================
    
    /**
     * TODO: מימוש sortActionsByPriority
     * ממיין רשימת פעולות לפי עדיפות (גבוה לנמוך).
     * השתמש ב-Comparator כמחלקה אנונימית!
     * 
     * @param actions רשימת הפעולות למיון
     */
    public void sortActionsByPriority(ArrayList<BattleAction> actions) {
        actions.sort(new Comparator<BattleAction>() {
            @Override
            public int compare(BattleAction a1, BattleAction a2) {
                // מיון מהעדיפות הגבוהה (100) לנמוכה (20)
                return a2.getPriority() - a1.getPriority();
            }
        });
    }
    
    /**
     * TODO: מימוש getActionsFilteredBy
     * מסנן פעולות לפי תנאי מסוים.
     * השתמש בממשק פונקציונלי!
     * 
     * @param actions רשימת הפעולות
     * @param filter הפילטר (ממשק עם מתודת test)
     * @return רשימה מסוננת
     */
    public ArrayList<BattleAction> getActionsFilteredBy(
            ArrayList<BattleAction> actions, ActionFilter filter) {
        ArrayList<BattleAction> List = new ArrayList<>();
        for (BattleAction action : actions) {
            if (filter.test(action)) {
                List.add(action);
            }
        }
        return List;
    }
    
    /**
     * ממשק פונקציונלי לסינון פעולות.
     */
    public interface ActionFilter {
        boolean test(BattleAction action);
    }
    
    // ============================================================
    // Utility Methods
    // ============================================================
    
    private void logMessage(String message) {
        battleLog.add(message);
        System.out.println(message);
    }
    
    // Getters
    public Character getPlayer() {
        return player;
    }
    
    public Character getEnemy() {
        return enemy;
    }
    
    public boolean isBattleEnded() {
        return battleEnded;
    }
    
    public Character getWinner() {
        return winner;
    }
    
    public ArrayList<String> getBattleLog() {
        return new ArrayList<>(battleLog);
    }
    
    public int getQueueSize() {
        return actionQueue.size();
    }
    
    public boolean isQueueEmpty() {
        return actionQueue.isEmpty();
    }
}
