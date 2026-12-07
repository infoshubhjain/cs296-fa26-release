(ns adventure.core-test
  (:require [clojure.test :refer [deftest is testing]]
            [adventure.core :as a]))

(defn command [state words]
  (binding [*out* (java.io.StringWriter.)]
    (a/respond state (a/canonicalize words))))

(deftest map-and-commands-test
  (is (>= (count a/init-rooms) 8))
  (is (= [:go :north] (a/canonicalize "Go North!")))
  (doseq [[words dir] [["n" :north] ["north" :north] ["go north" :north]
                       ["s" :south] ["south" :south] ["go south" :south]
                       ["e" :east] ["east" :east] ["go east" :east]
                       ["w" :west] ["west" :west] ["go west" :west]]]
    (is (= (a/go (assoc-in a/init-state [:adventurer :location] :hallway) dir)
           (command (assoc-in a/init-state [:adventurer :location] :hallway) words))))
  (is (= a/init-state (command a/init-state "west"))))

(deftest winning-path-test
  (let [s (-> a/init-state
              (command "take laptop")
              (command "north")
              (command "read invitation")
              (command "east")
              (command "east")
              (command "charge laptop")
              (command "north")
              (command "join call"))]
    (is (:won s))
    (is (:done s))
    (is (contains? (get-in s [:adventurer :inventory]) :charged-laptop))
    (is (not (contains? (get-in s [:adventurer :inventory]) :dead-laptop)))))

(deftest item-rules-test
  (testing "items must be present and carried for charging"
    (is (= a/init-state (command a/init-state "take charger")))
    (is (= a/init-state (command a/init-state "charge laptop")))
    (is (= a/init-state (command a/init-state "drop laptop")))
    (let [s (-> a/init-state (command "take laptop") (command "drop laptop"))]
      (is (contains? (get-in s [:rooms :entrance :contents]) :dead-laptop))
      (is (not (contains? (get-in s [:adventurer :inventory]) :dead-laptop)))))
  (testing "a dead laptop cannot win"
    (is (not (:won (command (assoc-in a/init-state [:adventurer :location] :interview-room)
                            "join call")))))
  (testing "the transformed laptop can be dropped and taken again"
    (let [s (-> a/init-state (command "take laptop")
                (assoc-in [:adventurer :location] :charging-station)
                (command "charge laptop")
                (command "drop laptop")
                (command "take laptop"))]
      (is (contains? (get-in s [:adventurer :inventory]) :charged-laptop)))))

(deftest information-commands-test
  (doseq [words ["look" "examine laptop" "i" "inventory" "help" "read invitation"]]
    (is (= a/init-state (command a/init-state words)))))

(deftest command-forms-test
  (doseq [words ["take laptop" "take the laptop"]]
    (is (contains? (get-in (command a/init-state words) [:adventurer :inventory])
                   :dead-laptop)))
  (doseq [words ["look at laptop" "look at the laptop"
                 "examine laptop" "examine the laptop"
                 "read the invitation" "charge" "join" "take" "drop"]]
    (is (= a/init-state (command a/init-state words)))))
