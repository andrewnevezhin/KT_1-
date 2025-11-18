(def min-range (atom 0))
(def max-range (atom 0))
(def current-guess (atom 0))

(defn start [min-val max-val]
  (reset! min-range min-val)
  (reset! max-range max-val)
  (println "Game started")
  (println "from" min-val "to" max-val))

(defn guess-my-number []
  (let [guess (+ @min-range (rand-int (- @max-range @min-range)))]
    (reset! current-guess guess)
    (println "Answer" guess)
    guess))

(defn smaller []
  (reset! max-range (dec @current-guess))
  (println "Answer smaller than" @current-guess)
  (guess-my-number))

(defn bigger []
  (reset! min-range (inc @current-guess))
  (println "Answer, bigger than" @current-guess)
  (guess-my-number))