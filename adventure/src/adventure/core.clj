;; ,-------------------------------------------------------------------------
;; | DONE:
;; | added taking items
;; | added some rooms and further directional commands
;; | added turn counter, made it so that turn passing can be "undone" (error function)
;; | add general user prompting
;; | finish map
;; | add take-laptop command
;; | add turn limit and time-tracker
;; | add concrete final items and map
;; `-------------------------------------------------------------------------
;; ,-------------------------------------------------------------------------
;; | TODO:
;; | nothing :)
;; `-------------------------------------------------------------------------

(ns adventure.core
  (:require [clojure.string :as str]
            [clojure.core.match :refer [match]]))


;; # The world
(defn dont-elapse-turn [state]
  (assoc-in state [:turns_remaining] (inc (get-in state [:turns_remaining]))))
(defn error [err state]
  (println err)
  (dont-elapse-turn state))

(defn print-through-items [prefix thing suffix]
  (if (empty? thing)
    ()
    (do
      (println (str (first prefix) (first thing) suffix))
      (if (empty? (rest thing)) () (print-through-items (rest prefix) (rest thing) suffix)))))



(def init-rooms
  {:fl_0_secretbase {:desc "Your secret base. There are a great many fascinating Science Machines here, the most powerful of which is capable of calculating the DOOMSDAY EQUATION whenever you DEPOSIT enough laptops into its many ports."
                     :title "Super-Secret Base"
                     :init_suspicion 0
                     :laptops 0
                     :dir {:south :fl_0_hallway_E}
                     :contents #{:freeze_gun_off}}
   :fl_0_hallway_E {:desc "A hallway leading to lab spaces in the basement."
                    :title "Basement hallway"
                    :init_suspicion 1
                    :laptops 1
                    :dir {:north :fl_0_secretbase, :west :fl_0_open_area}
                    :contents #{}}
   :fl_0_open_area {:desc "You see a great many students. Some are studying. Some are deep in discussion about what you can but assume are important, studious matters. One appears to be playing the 2017 metroidvania Hollow Knight."
                    :title "Basement Open Space"
                    :init_suspicion 3
                    :laptops 10
                    :dir {:east :fl_0_hallway_E, :up :first_floor_atrium, :west :fl_0_hallway_W}
                    :contents #{}}
   :fl_0_lecture_hall {:desc "You see a great many comfy-looking chairs here. One day, they shall be yours."
                       :title "Basement Small Lecture Hall"
                       :init_suspicion 3
                       :laptops 3
                       :dir {:north :fl_0_hallway_W}
                       :contents #{}}
   :fl_0_hallway_W {:desc "This small hallway pokes between a few meeting rooms in the basement."
                    :title "Basement Cramped Hallway"
                    :init_suspicion 3
                    :laptops 2
                    :dir {:east :fl_0_open_area, :south :fl_0_lecture_hall}
                    :contents #{}}

   :first_floor_atrium {:desc "A large atrium, full of students studying and many posters detailing the Wonders of Computer Science."
                        :title "First Floor Atrium"
                        :laptops 4
                        :dir {:north :OCT_room, :south :UG_advising, :down :fl_0_open_area, :east :fl_1_coffeeshop, :up :fl_2_atrium}
                        :init_suspicion 1
                        :contents #{:crude_sculpture}}
   :OCT_room {:desc "The Organization for Computing Things is the premiere Computing Organization in the Sybil Centre. This room is filled with all sorts of classic Computing Things, from stickers to books to monitors and odd cardboard constructs."
              :title "OCT room"
              :dir {:south :first_floor_atrium}
              :init_suspicion 1
              :laptops 5
              :contents #{:stickers}}
   :UG_advising {:desc "There are a great many people in here, doing the non-evil work of making sure students can do all of the learning they want to. You hold a soft spot for several of them, but recognize that they do currently posess computing power that will get in the way of your machinations"
                 :title "Undergraduate Advising Offices"
                 :dir {:north :first_floor_atrium, :east :G_advising}
                 :init_suspicion 1
                 :laptops 3
                 :contents #{}}
   :G_advising {:desc "These rooms are mysterious, and filled with what you assume to be many secrets."
                :title "Graduate Advising Offices"
                :dir {:west :UG_advising}
                :init_suspicion 3
                :laptops 3
                :contents #{}}
   :fl_1_coffeeshop {:desc "A cheerful individual is offering coffee to the desiring student (which does appear to be many, many of the individuals dotting this area.)"
                     :title "Coffee Shop"
                     :dir {:east :first_floor_atrium, :west :fl_1_Auditorium}
                     :init_suspicion 2
                     :laptops 8
                     :contents #{:tea}}
   :fl_1_Auditorium {:desc "A vast auditorium where you sense Exciting Things could happen. You also get the feeling that this would be a great place to appear on a projected feed, declaring your machinations to the World. You stick a pin in this thought. A poisoned pin, of course."
                     :title "Large Auditorium"
                     :dir {:east :fl_1_coffeeshop}
                     :laptops 6
                     :init_suspicion 1
                     :contents #{}}
   :fl_2_atrium {:desc ""
                 :title "Second Floor Atrium"
                 :dir {:down :first_floor_atrium, :east :fl_2_lecture_hall, :west :fl_2_study_spot, :up :fl_3_study_spot}
                 :laptops 5
                 :init_suspicion 1
                 :contents #{}}
   :fl_2_lecture_hall {:desc ""
                       :title "Second Floor Lecture Hall"
                       :dir {:west :fl_2_atrium}
                       :laptops 7
                       :init_suspicion 3
                       :contents #{}}
   :fl_2_study_spot {:desc "A collection of low, comfy chairs circle around a strange plant."
                     :title "Second Floor Study Spot"
                     :init_suspicion 1
                     :dir {:east :fl_2_atrium}
                     :laptops 4
                     :contents #{:odd_plant}}
   :fl_3_study_spot {:desc "A collection of excitingly-colored, comfy chairs circle around a mysterious, oddly lumpy sculpture."
                     :title "Third Floor Study Spot"
                     :init_suspicion 1
                     :dir {:down :fl_2_atrium, :east :fl_3_offices_east, :south :fl_3_offices_west, :west :fl_3_offices_west}
                     :laptops 3
                     :contents #{:odd_sculpture}}
   :fl_3_offices_east {:desc "You pass by many posters that proclaim loudly to their general surroundings that Science Has Happened Here. You would be more appreciative if it was Evil Science, but reflect that all science can be made Evil Science with proper planning."
                       :title "Third Floor Offices (east)"
                       :init_suspicion 2
                       :dir {:north :fl_3_offices_north, :west :fl_3_study_spot, :south :fl_3_offices_west}
                       :laptops 5
                       :contents #{}}
   :fl_3_offices_west {:desc "You pass by the doors of many proffessors' offices. One of them seems to contain a glowing crystal, exuding cold..."
                       :title "Third Floor Offices (west)"
                       :init_suspicion 2
                       :laptops 5
                       :dir {:east :fl_3_study_spot}
                       :contents #{:ice_gem}}

   :fl_3_offices_north {:desc "Passing by another row of offices, a slowly revolving robotic arm catches your eye. Once your Doomsday Equation has been deduced, perhaps this arm shall hold up a sign proclaiming your magnificence."
                        :title "Third Floor Offices (north)"
                        :init_suspicion 2
                        :laptops 6
                        :dir {:south :fl_3_offices_east}
                        :contents #{}}})
(:north (:dir (init-rooms :first_floor_atrium)))
(def init-items
  {:crude_sculpture {:desc "A crude LEGO (R) sculpture of the building you are standing within"
                     :understand #{:sculpture, :lego_sculpture, :the_sculpture, :a_lego_sculpture}
                     :name "Lego Sculpture"
                     :fixed true
                     :singular true
                     :hidden false}
   :freeze_gun_off {:desc "A gun for freezing your opponents. Has an Ice Cream setting for when you are feeling peckish. But you're On the Job right now. It is currently deactivated. You must need something else to turn it on. You remember leaving a power crystal on the third floor."
                    :understand #{:freeze, :freeze_gun, :gun, :zapper, :inactive_freeze_gun}
                    :name "Freeze Gun - inactive"
                    :fixed false
                    :singular true
                    :hidden false}
   :freeze_gun_on {:desc "A gun for freezing your opponents. Has an Ice Cream setting for when you are feeling peckish. But you're On the Job right now. It is currently activated."
                   :understand #{:freeze, :freeze_gun, :gun, :zapper}
                   :name "Freeze Gun - active"
                   :fixed false
                   :singular true
                   :hidden false}
   :ice_gem {:desc "A mysterious gem, very to the touch. It could be useful in Activating something..."
             :understand #{:ice, :gem, :ice_gem, :gemstone}
             :name "Ice Gem"
             :fixed false
             :singular true
             :hidden false}
   :map {:desc "A map to your secret base! It looks like it's somewhere to the EAST of the basement atrium."
         :understand #{:map, :base_map, :diagram}
         :name "Secret Base Map"
         :fixed false
         :singular true
         :hidden false}
   :testrock {:desc "It's a rock"
              :understand #{:rock}
              :name "Cool Rock"
              :fixed false
              :singular true
              :hidden false}
   :odd_plant {:desc "An odd, cactus-like plant. It strikes you that no fake plant could look this decrepit. It must, then, be real."
               :understand #{:plant :cactus :odd_plant :odd}
               :name "Odd Plant"
               :fixed true
               :singular true
               :hidden false}

   :odd_sculpture {:desc "An odd, lumpy sculpture. You ponder its meaning through an expressionist lens."
                   :understand #{:sculpture :odd_sculpture :odd}
                   :name "Odd Sculpture"
                   :fixed true
                   :singular true
                   :hidden false}
   :tea {:desc "A piping hot cup of tea. It is prepared just how you like it. Stolen."
         :understand #{:teacup, :tea_cup, :tea, :cup, :cup_of_tea}
         :name "Cup of Tea"
         :fixed false
         :singular true
         :hidden false
         :init_appearance "You note an unattended cup of tea lying around, surely no-one would mind if you took it."}
   :stickers {:desc "Cheerful stickers. Some contain amusing slogans, some have cute mascots on them. Some advertise companies that have done terrible, terrible things to this planet. As an aspiring evil genius, you approve."
              :understand #{:sticker, :stickers}
              :name "Stickers"
              :fixed false
              :singular true
              :hidden false}})




(empty? (rest [1]))


(defn update-freeze [state rms]
  (let [ftime (get-in state [:rooms (first rms) :freeze_time])]
    (if (or (nil? (rest rms)) (empty? (rest rms))) state (update-freeze
                                                          (assoc-in state [:rooms (first rms) :freeze_time] (if (or (= ftime 0) (nil? ftime)) 0 (- ftime 1)))
                                                          (rest rms)))))
;; (update-freeze init-state (keys init-rooms))


(map (get-in init-rooms [:fl_0_open_area]))

(for [x (get-in init-rooms [:first_floor_atrium :contents])] (let [und (get-in init-items [x :understand])] (if (nil? und) () (print und))))

(def init-adventurer
  {:location :first_floor_atrium
   :inventory #{:map :testrock :freeze_gun_off :ice_gem}
   :tick 0
   :seen #{}
   :held_laptops 0
   :score 0})

(def init-turns 70)

(def init-state
  {:rooms init-rooms
   :items init-items
   :turns_remaining init-turns
   :adventurer init-adventurer
   :result_state 0})

;; # Parsing


(parse-long "10100101")
(defn maybe-int [input]
  (if (re-matches #"-?[0-9]+" input) (parse-long input) (keyword (str/lower-case input))))

(defn canonicalize [input]
  (mapv maybe-int (str/split input #"[ .\t!]+")))

(canonicalize "hello world 123")


(first (first {:a :b}))

;; # Actions
;;
;; Unlike the interaction MP, these actions print their output directly and
;; return only the new state.



(defn print-through-dirs [loc state] (if (empty? loc) ()
                                         (do
                                           (println (str  "Going " (clojure.string/upper-case (name (first (first loc)))) ": " (get-in state [:rooms (second (first loc)) :title])))
                                           (print-through-dirs (rest loc) state))))



(defn status
  "Say where the adventurer is. Give the long description on the first visit."
  [state]
  (let [location (get-in state [:adventurer :location])
        room (get-in state [:rooms location])]

    (print (str "\n***< " (:title room) " >***   (You have " (get-in state [:turns_remaining]) " turns left)  (Your score is " (get-in state [:adventurer :score]) ")"))

    (when-not (contains? (get-in state [:adventurer :seen]) location)
      (print (str " \n" (:desc room))))
    (println)
    (print-through-dirs (get-in state [:rooms location :dir]) state)
    (when-not (empty? (get-in room [:contents]))
      (print-through-items (map #(if (nil? (get-in state [:items % :init_appearance])) (if (get-in state [:items % :singular]) "You see a " "You see ") (get-in state [:items % :init_appearance])) (get-in room [:contents]))  (map #(if (nil? (get-in state [:items % :init_appearance]))  (str (get-in state [:items % :name]) " here.") "") (get-in room [:contents])) ""))

    (let [laptops (get-in room [:laptops])]
      (when-not (= location :fl_0_secretbase) (println (str "there " (if (= laptops 1) "is " "are ") laptops " laptop" (when (not (= laptops 1)) "s") " here."))))

    (if (> (:init_suspicion room) 2) (println "\nThere is heightened suspicion here") nil)
    ;; (println)
    (when (and (not (nil? (get-in room [:freeze_time]))) (> (get-in room [:freeze_time]) 0))
      (println "this room is frozen"))

    (update-in (update-freeze state (keys (get-in state [:rooms])))
               [:adventurer :seen] conj location)))

(defn go
  "Move in direction dir, if there is an exit that way."
  [state dir]
  (let [location (get-in state [:adventurer :location])
        dest (get-in state [:rooms location :dir dir])]
    (if (nil? dest)
      (error "You can't go that way." state)
      (assoc-in (assoc-in state [:adventurer :seen] (conj (get-in state [:adventurer :seen]) (get-in state [:adventurer :location]))) [:adventurer :location] dest))))

(defn quit [state]
  (println "You quit your machinations. But one day, your plots shall come to fruition.")
  (assoc state :done true))

(defn get-rec-name [l strin]
  (if (empty? (rest l))
    (str strin (name (first l)))
    (str strin (name (first l)) "_" (get-rec-name (rest l) strin))))

;; allows for something similar to the Inform7 "Understand" keyword
(defn get-item-w-understand-in [all_items list_of_present_item_keys understood_key]
  (if (empty? list_of_present_item_keys)
    nil
    (do
      ;; (println (first list_of_present_item_keys))
      ;; (println (get-in all_items [(first list_of_present_item_keys) :understand]))

      (if (contains? (get-in all_items [(first list_of_present_item_keys) :understand]) understood_key) (first list_of_present_item_keys) (get-item-w-understand-in all_items (rest list_of_present_item_keys) understood_key)))))



(defn take-thing [state thing]
  (if (empty? thing)
    (error "Please provide something to take" state)
    (let [all_items (get-in state [:items])
          location (get-in state [:adventurer :location])
          stuff (get-in state [:rooms location :contents])
          concatted (keyword (get-rec-name thing ""))
          result-thing (get-item-w-understand-in all_items stuff concatted)]
      ;; (println concatted)
      ;; (println result-thing)
      ;; (println location)
      ;; (println (get-in all_items [result-thing :fixed]))
      ;; ;; (println (stuff thing))
      ;; (println stuff)
      ;; (println  (first thing))  
      (if (and (contains? stuff result-thing) (not (nil? result-thing)))
        (if (get-in all_items [result-thing :fixed])
          (error "That item is secured to the ground, you cannot take it." state)
          (do
            (println (str "You took the " (get-in all_items [result-thing :name])))

            (assoc-in
             (assoc-in state [:adventurer :inventory] (conj (get-in state [:adventurer :inventory]) result-thing)) [:rooms location :contents]
             (set (remove #{result-thing}
                          (get-in state [:rooms location :contents]))))))
        (error "That item doesn't exist in that location." state)))))

(defn drop-thing [state thing]
  (if (empty? thing) (error "Please provide something to drop." state)
      (let [all_items (get-in state [:items])
            location (get-in state [:adventurer :location])
            inventory (get-in state [:adventurer :inventory])
            concatted (keyword (get-rec-name thing ""))
            result-inv (get-item-w-understand-in all_items inventory concatted)]
        (if (not (nil? result-inv))
          (do (println "Dropped.")
              (println "")
              (update-in (update-in (dont-elapse-turn state) [:rooms location :contents] conj result-inv) [:adventurer :inventory] #(remove #{result-inv} %)))
          (do (println "You aren't carrying that.")
              (dont-elapse-turn state))))))

(println (get-in (drop-thing init-state [:rock]) [:adventurer :inventory]))



(defn examine-thing [state thing]
  (if (empty? thing)
    (error "Please provide something to examine." state)
    (let [all_items (get-in state [:items])
          location (get-in state [:adventurer :location])
          stuff (get-in state [:rooms location :contents])
          inventory (get-in state [:adventurer :inventory])
          concatted (keyword (get-rec-name thing ""))
          result-thing (get-item-w-understand-in all_items stuff concatted)
          result-inv (get-item-w-understand-in all_items inventory concatted)]
      (if (not (nil? result-thing))
        (do
          (println (get-in all_items [result-thing :desc]))
          (println)
          (dont-elapse-turn state))
        (if (not (nil? result-inv))
          (do
            (println (get-in all_items [result-inv :desc]))
            (println)
            (dont-elapse-turn state))
          (error "That item doesn't exist in that location.\n" state))))))
;; (take-thing init-state [:lego :sculpture])
;; 
;; (take-thing init-state :cobras)
;; (take-thing init-state [:cheese])
;; (take-thing init-state [:magic_thing])

(defn inventory [state]

  (if (empty? (get-in state [:adventurer :inventory]))
    (do
      (println (str "Laptops held: " (get-in state [:adventurer :held_laptops])))
      (println "Inventory empty")
      (dont-elapse-turn state))
    (do
      (println "Inventory:")
      (println (str "Laptops held: " (get-in state [:adventurer :held_laptops])))
      (print-through-items (repeat (count (get-in state [:adventurer :inventory])) "- ") (map #(get-in state [:items % :name]) (get-in state [:adventurer :inventory])) "")
      (dont-elapse-turn state))))
(get-in init-state [:rooms :G_advising :laptops])

(defn steal [state]
  (let [location (get-in state [:adventurer :location])
        room_laptopnum (get-in state [:rooms location :laptops])
        room_suspicion (get-in state [:rooms location :init_suspicion])
        room (get-in state [:rooms location])]
    (if (<= room_laptopnum 0)
      (do
        (println "but there aren't any laptops here to steal")
        state)
      (if (>= (get-in state [:adventurer :held_laptops]) 5)
        (do
          (println "You're holding too many right now. Deposit them in your Secret Base.")
          (dont-elapse-turn state))
        (if (and (not (nil? (get-in room [:freeze_time]))) (> (get-in room [:freeze_time]) 0))
          (do
            (println "In the briefly-frozen room, no-one notices your theft!")
            (update-in  (update-in state [:adventurer :held_laptops] inc)  [:rooms location :laptops] dec))
          (do
            (if (> room_suspicion 4) (println "This room will be dangerous soon!")
                (if (> room_suspicion 3) (println "People here are getting quite suspicious of you!") ()))
            (if (> room_suspicion 5) (do
                                       (println "People here are getting supsicious of you, and your stolen laptops are removed from your bag!")
                                       (update-in (update-in (assoc-in state [:adventurer :held_laptops] 0) [:rooms location :init_suspicion] inc) [:rooms location :laptops] dec))
                (update-in (update-in (update-in state [:adventurer :held_laptops] inc) [:rooms location :init_suspicion] inc) [:rooms location :laptops] dec))))))))

init-state
(defn help [state]
  (do
    (println "Welcome to \"The Doomsday Equation\", a short heist game")
    (println "Your goal is to steal as many laptops as you can from the Tommy Q Sybil Center for the Computational Sciences, so that you can complete your dastardly scheming to deduce the Doomsday Equation.")
    (println "Some helpful actions: ")
    (println "** steal: Steal one (1) laptop from the surrounding area. Be sure not to get caught!")
    (println "** freeze: (when your freeze ray is equipped), freeze your surroundings to avoid immediate suspicion")
    (println "Standard commands used in interactive fiction are supplied:")
    (println "** Go north/south/east/west/up/down will move you around the map")
    (println "** inventory or simply 'i' will show you your inventory")
    (println "** examine or simply 'x' will take a look at an object in the room with you")
    (println "** take [an object] will give you that object, if of course it is takeable")
    (dont-elapse-turn state)))

(defn freeze [state]
  (let [location (get-in state [:adventurer :location])
        freezetime (get-in state [:rooms location :freeze_time])
        has_freezegun (contains? (set (get-in state [:adventurer :inventory])) :freeze_gun_on)
        has_freezegunoff (contains? (set (get-in state [:adventurer :inventory])) :freeze_gun_off)]
    (if has_freezegun
      (do (println "kerzap! You freeze your immediate surroundings. You get the sense your criminal activities won't attract much attention ... for the moment.")
          (assoc-in state [:rooms location :freeze_time] 5))
      (do (if has_freezegunoff (println "But your freeze gun isn't activated yet! You need to find something to help do that!") (println "You're not holding anything that can freeze stuff!")) state))))

(defn deposit [state]
  (println (str "You deposit the laptops. Your score is " (+ (get-in state [:adventurer :score]) (get-in state [:adventurer :held_laptops]))))
  (if (>= (+ (get-in state [:adventurer :held_laptops]) (get-in state [:adventurer :score])) 20) (do
                                                                                                   (println "At last... The computational power is maxed out! Your Doomsday Equation can now enact your villainous plots. Excellent. Truly excellent.")
                                                                                                   (assoc-in (update-in (assoc-in state [:done] true) [:adventurer :score] + (get-in state [:adventurer :held_laptops])) [:adventurer :held_laptops] 0))
      (assoc-in (update-in state [:adventurer :score] + (get-in state [:adventurer :held_laptops])) [:adventurer :held_laptops] 0)))




(defn try-activate [state]
  (let [has_freezegun (contains? (set (get-in state [:adventurer :inventory])) :freeze_gun_off)
        has_crystal (contains? (set (get-in state [:adventurer :inventory])) :ice_gem)
        has_onfreezegun (contains? (set (get-in state [:adventurer :inventory])) :freeze_gun_on)]
    (if (and has_freezegun has_crystal)
      (do (println "With a \"zap!\" You turn on your freeze gun")
          (update-in (update-in (update-in state [:adventurer :inventory] #(remove #{:ice_gem} %)) [:adventurer :inventory] conj :freeze_gun_on) [:adventurer :inventory] #(remove #{:freeze_gun_off} %)))
      (do (if has_onfreezegun
            (do (println "You already have an active freeze gun") (state))
            (if has_freezegun
              (println "You need something else ... try looking on the third floor!")
              (println "Activate what?")))
          (dont-elapse-turn state)))))

(try-activate init-state)

(defn look [state]
  (println (str " " (get-in state [:rooms (get-in state [:adventurer :location]) :desc])))
  (dont-elapse-turn state))

(defn respond
  "Given a state and a canonicalized command, carry it out and return the new state."
  [state command]
  ;; (println command)
  (match command
    [:n]                (go state :north)
    [:north]            (go state :north)
    [:go :north]        (go state :north)
    [:e]                (go state :east)
    [:east]             (go state :east)
    [:go :east]         (go state :east)
    [:w]                (go state :west)
    [:west]             (go state :west)
    [:go :west]         (go state :west)
    [:s]                (go state :south)
    [:south]            (go state :south)
    [:go :south]        (go state :south)
    [:u]                (go state :up)
    [:up]               (go state :up)
    [:go :up]           (go state :up)
    [:d]                (go state :down)
    [:down]             (go state :down)
    [:go :down]         (go state :down)
    [:quit]             (quit state)
    [:look]             (look state)
    [:log]              (do (print state) state)
    [:i]                (inventory state)
    [:inventory]        (inventory state)
    [:help]             (help state)
    [:deposit]          (deposit state)
    [:steal]            (steal state)
    [:freeze]           (freeze state)
    [:take :laptop]     (steal state)
    [:take :computer]   (steal state)

    :else
    (match (first command)
      :t          (take-thing state (rest command))
      :take       (take-thing state (rest command))
      :x          (examine-thing state (rest command))
      :examine    (examine-thing state (rest command))
      :drop       (drop-thing state (rest command))
      :activate   (try-activate state)
      :else
      (error "I don't understand." state))))

;; # Main loop


(defn -main
  "Initialize the adventure.  Run with `clojure -M:run`."
  [& args]
  (println "Welcome to \"The Doomsday Equation\"")
  (println "")
  (println "")
  (loop [state init-state]
    (let [state (status state)
          _ (print "> ")
          _ (flush)
          line (read-line)]
      (if (nil? line)                   ; end of input (Ctrl+D)
        (quit state)
        (let [new-state (respond (assoc-in state [:turns_remaining] (dec (get-in state [:turns_remaining]))) (canonicalize line))]
          (if (:done new-state)
            ()
            (if (= 0 (get-in new-state [:turns_remaining])) (println "You have run out of time... and what suspicion you have raised has made people nervous. You can see the Authorities coming, ready to confiscate your Doomsday Equation before you can use it to enact your plots.") (recur (update-in new-state [:adventurer :tick] inc)))))))))