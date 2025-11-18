(defrecord Position [x y])
(defrecord PlotterState [position angle color carriage-state])

(def CarriageState
  {:up :up
   :down :down})

(def LineColor
  {:black "black"
   :red "red"
   :green "green"})

(defn draw-line [prt from to color]
  (prt (str "...Drawing line from (" (:x from) ", " (:y from) ") to (" (:x to) ", " (:y to) ") using " color " color.")))

(defn calc-new-position [distance angle {:keys [x y]}]
  (let [angle-in-rads (* angle (/ Math/PI 180.0))
        new-x (Math/round (+ x (* distance (Math/cos angle-in-rads))))
        new-y (Math/round (+ y (* distance (Math/sin angle-in-rads))))]
    (->Position new-x new-y)))

(defn move [prt distance state]
  (let [new-position (calc-new-position distance (:angle state) (:position state))]
    (if (= (:carriage-state state) (:down CarriageState))
      (do
        (draw-line prt (:position state) new-position (:color state))
        (assoc state :position new-position))
      (do
        (prt (str "Moving " distance " from point (" (:x (:position state)) ", " (:y (:position state)) ")"))
        (assoc state :position new-position)))))

(defn turn [prt angle state]
  (prt (str "Turning " angle " degrees"))
  (assoc state :angle (mod (+ (:angle state) angle) 360.0)))

(defn carriage-up [prt state]
  (prt "Raising carriage")
  (assoc state :carriage-state (:up CarriageState)))

(defn carriage-down [prt state]
  (prt "Lowering carriage")
  (assoc state :carriage-state (:down CarriageState)))

(defn set-color [state prt color]
  (prt (str "Setting " color " line color."))
  (assoc state :color color))

(defn set-position [state prt position]
  (prt (str "Setting carriage position to (" (:x position) ", " (:y position) ")."))
  (assoc state :position position))

(defn draw-triangle [prt size state]
  (let [state (carriage-down prt state)]
    (loop [i 0 state state]
      (if (< i 3)
        (let [state (move prt size state)]
          (recur (inc i) (turn prt 120.0 state)))
        (carriage-up prt state)))))

(defn draw-square [prt size state]
  (let [state (carriage-down prt state)]
    (loop [i 0 state state]
      (if (< i 4)
        (let [state (move prt size state)]
          (recur (inc i) (turn prt 90.0 state)))
        (carriage-up prt state)))))

(defn initialize-plotter-state [position angle color carriage-state]
  (->PlotterState position angle color carriage-state))

(def printer println)

(def init-position (->Position 0 0))
(def init-color (:black LineColor))
(def init-angle 0.0)
(def init-carriage-state (:up CarriageState))

(def plotter-state (initialize-plotter-state init-position init-angle init-color init-carriage-state))

(defn -main []
  (println "Starting to draw triangle...")
  (let [state (draw-triangle printer 100.0 plotter-state)]
    (println "Triangle drawn. Current state:" state)
    (let [new-state (-> state
                        (set-position printer (->Position 10 10))
                        (set-color printer (:red LineColor)))]
      (println "Position and color updated. New state:" new-state)
      (draw-square printer 80.0 new-state)
      (println "Square drawn"))))