(ns adventure.core
  (:require [clojure.string :as str]))

;; STARTER STRUCTURE: rooms, items, adventurer, and state maps; game data replaced.
(def init-rooms
  {:entrance {:title "at the career center entrance"
              :desc "Your interview starts soon. Your laptop is on the bench. A sign points north to reception. Type help for commands."
              :dir {:north :reception} :contents #{:dead-laptop}}
   :reception {:title "at reception"
               :desc "The receptionist says, 'The room on your invitation changed. Read it again; the new room is written on the back.' The hallway is east, and the waiting area is north."
               :dir {:south :entrance :east :hallway :north :waiting-area} :contents #{}}
   :waiting-area {:title "in the waiting area"
                  :desc "Other candidates are rehearsing introductions. A notice says the interview room is east."
                  :dir {:south :reception :east :interview-room} :contents #{}}
   :hallway {:title "in the hallway"
             :desc "Signs point north to IT, south to the cafe, and east to the charging station."
             :dir {:west :reception :north :it-desk :south :cafe :east :charging-station} :contents #{}}
   :cafe {:title "in the cafe"
          :desc "The espresso machine is louder than any interview call. A door east leads to a quiet booth."
          :dir {:north :hallway :east :quiet-booth} :contents #{}}
   :quiet-booth {:title "in the quiet booth"
                 :desc "A sign says video calls here are reserved for staff. Your interview is in the room upstairs."
                 :dir {:west :cafe :north :charging-station} :contents #{}}
   :it-desk {:title "at the IT desk"
             :desc "The technician points you to the charging station, south of here through the hallway."
             :dir {:south :hallway} :contents #{}}
   :charging-station {:title "at the charging station"
                      :desc "A working charger is plugged into the wall. You can charge your laptop here."
                      :dir {:west :hallway :south :quiet-booth :north :interview-room} :contents #{}}
   :interview-room {:title "in the interview room"
                    :desc "Room 204. The interviewer is waiting on a video call. Join the call with a charged laptop."
                    :dir {:west :waiting-area :south :charging-station} :contents #{}}})

(def init-items
  {:dead-laptop {:name "a dead laptop" :desc "Your laptop has no battery. Find a place to charge it."}
   :charged-laptop {:name "a charged laptop" :desc "Your laptop is charged and ready for the interview."}
   :invitation {:name "an invitation" :desc "The front says Room 102. On the back: CHANGE OF ROOM — 204."}})

(def init-adventurer
  {:location :entrance :inventory #{:invitation} :tick 0 :seen #{}})

(def init-state
  {:rooms init-rooms :items init-items :adventurer init-adventurer})
;; END STARTER STRUCTURE

;; STARTER CODE: input parsing, unchanged.
(defn canonicalize [input]
  (->> (str/split (str/lower-case input) #"[^a-z0-9]+")
       (remove str/blank?)
       (mapv keyword)))
;; END STARTER CODE

;; STARTER CODE: room status, unchanged.
(defn status [state]
  (let [location (get-in state [:adventurer :location])
        room (get-in state [:rooms location])]
    (print (str "You are " (:title room) "."))
    (when-not (contains? (get-in state [:adventurer :seen]) location)
      (print (str " " (:desc room))))
    (println)
    (update-in state [:adventurer :seen] conj location)))
;; END STARTER CODE

;; STARTER FUNCTION: movement rewritten with the same exit-map rule.
(defn go [state dir]
  (if-let [dest (get-in state [:rooms (get-in state [:adventurer :location]) :dir dir])]
    (assoc-in state [:adventurer :location] dest)
    (do (println "You can't go that way.") state)))
;; END STARTER FUNCTION

(defn look [state]
  (let [room (get-in state [:rooms (get-in state [:adventurer :location])])]
    (println (:desc room))
    (when (seq (:contents room))
      (println "You see" (str/join ", " (map #(get-in state [:items % :name]) (:contents room))) "."))
    (println "Exits:" (str/join ", " (map name (keys (:dir room)))))
    state))

(defn item-here [state word]
  (some #(when (= word (if (= % :invitation) :invitation :laptop)) %)
        (concat (get-in state [:adventurer :inventory])
                (get-in state [:rooms (get-in state [:adventurer :location]) :contents]))))

(defn examine [state word]
  (if-let [item (item-here state word)]
    (println (get-in state [:items item :desc]))
    (println "You don't see that here."))
  state)

(defn inventory [state]
  (println "You carry:"
           (if-let [items (seq (get-in state [:adventurer :inventory]))]
             (str/join ", " (map #(get-in state [:items % :name]) items))
             "nothing"))
  state)

(defn take-item [state word]
  (let [location (get-in state [:adventurer :location])
        item (some #(when (= word (if (= % :invitation) :invitation :laptop)) %)
                   (get-in state [:rooms location :contents]))]
    (if item
      (do (println "Taken.")
          (-> state
              (update-in [:rooms location :contents] disj item)
              (update-in [:adventurer :inventory] conj item)))
      (do (println "You can't take that here.") state))))

(defn drop-item [state word]
  (let [item (some #(when (= word (if (= % :invitation) :invitation :laptop)) %)
                   (get-in state [:adventurer :inventory]))]
    (if item
      (do (println "Dropped.")
          (-> state
              (update-in [:adventurer :inventory] disj item)
              (update-in [:rooms (get-in state [:adventurer :location]) :contents] conj item)))
      (do (println "You aren't carrying that.") state))))

(defn charge [state]
  (cond
    (not= :charging-station (get-in state [:adventurer :location]))
    (do (println "You need the charging station.") state)
    (contains? (get-in state [:adventurer :inventory]) :dead-laptop)
    (do (println "You charge your laptop. It's ready for the interview.")
        (update-in state [:adventurer :inventory] #(-> % (disj :dead-laptop) (conj :charged-laptop))))
    :else (do (println "You need to carry a dead laptop to charge it.") state)))

(defn join-call [state]
  (if (and (= :interview-room (get-in state [:adventurer :location]))
           (contains? (get-in state [:adventurer :inventory]) :charged-laptop))
    (do (println "You join the call in Room 204. The interviewer smiles. You made it!")
        (assoc state :done true :won true))
    (do (println "You need to be in the interview room with a charged laptop.") state)))

;; STARTER CODE: quit, unchanged.
(defn quit [state]
  (println "Goodbye!")
  (assoc state :done true))
;; END STARTER CODE

(def directions {:n :north :north :north :s :south :south :south
                 :e :east :east :east :w :west :west :west})

;; STARTER FUNCTION: command dispatch rewritten for this game.
(defn respond [state command]
  (let [dir (or (when (= 1 (count command)) (directions (first command)))
                (when (and (= 2 (count command)) (= :go (first command)))
                  (directions (second command))))
        item (cond
               (= 2 (count command)) (second command)
               (and (= 3 (count command)) (= :the (second command))) (nth command 2))]
    (cond
      dir (go state dir)
      (#{[:look] [:look :around]} command) (look state)
      (and (= :examine (first command)) item) (examine state item)
      (and (= :look (first command)) (= :at (second command))
           (#{3 4} (count command))
           (or (= 3 (count command)) (= :the (nth command 2))))
      (examine state (last command))
      (#{[:read :invitation] [:read :the :invitation]} command) (examine state :invitation)
      (#{[:i] [:inventory]} command) (inventory state)
      (and (= :take (first command)) item) (take-item state item)
      (and (= :drop (first command)) item) (drop-item state item)
      (#{[:charge :laptop] [:charge :the :laptop]} command) (charge state)
      (#{[:join :call] [:join :the :call]} command) (join-call state)
      (= [:help] command) (do (println "Commands: n/s/e/w, go north/south/east/west, look, examine, read invitation, inventory (i), take, drop, charge laptop, join call, quit.") state)
      (= [:quit] command) (quit state)
      :else (do (println "I don't understand. Type help for commands.") state))))
;; END STARTER FUNCTION

;; STARTER LOOP: the game title was added; the loop is otherwise unchanged.
(defn -main [& args]
  (println "The Interview Is in Ten Minutes")
  (loop [state init-state]
    (let [state (status state)
          _ (println "What do you want to do?")
          _ (print "> ")
          _ (flush)
          line (read-line)]
      (if (nil? line)
        (quit state)
        (let [new-state (respond state (canonicalize line))]
          (when-not (:done new-state)
            (recur (update-in new-state [:adventurer :tick] inc))))))))
;; END STARTER LOOP
