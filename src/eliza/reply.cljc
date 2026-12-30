(ns eliza.reply
  "How ELIZA answers, ported from Weizenbaum's 1965 MAD-SLIP code in
   ELIZA/src/ELIZA/eliza.mad. It is pure Clojure, so it also runs outside the app.

   (start script) gives ELIZA's state before the user says anything, and
   (respond state line) the state after LINE, with ELIZA's answer in :reply and
   how it was chosen in :trace.

   Where the MAD code's functions went: TESTS is in scan, YMATCH is match, ASSMBL
   is assemble, REGEL is in remember, and HASH is memory-index."
  (:require
    [clojure.string :as str]
    [eliza.script :as script]))

(defn start [script]
  {:script script
   ;; The original's LIMIT: it counts the user's lines, 1 to 4 and around again.
   :limit 1
   ;; How many times each rule has answered, by [keyword rule-number].
   :uses {}
   ;; Replies saved for a line with no keyword, oldest first.
   :memory []
   :reply nil
   :trace nil})

;; --- the user's line -----------------------------------------------------

(def ^:private phrase-ends
  "ELIZA answers one phrase of a line. The original has . , and BUT."
  #{"." "," "BUT" "?" "!"})

(defn- words-of
  "LINE in capitals. A phone may type a curly apostrophe; the script has only
   straight ones."
  [line]
  (script/tokens (str/upper-case (str/replace line "\u2019" "'"))))

(defn- scan
  "Read WORDS up to the end of the first phrase that has a keyword with rules,
   replacing words as the script says. The first such keyword in the phrase wins,
   unless a later one has a higher rank."
  [keywords words]
  (loop [[word & more :as words] words
         phrase []
         chosen nil
         top-rank 0]
    (cond
      (empty? words)
      {:phrase phrase :keyword chosen}

      (contains? phrase-ends word)
      (if chosen
        {:phrase phrase :keyword chosen}
        (recur more [] nil 0))

      :else
      (let [{:keys [becomes rank rules]} (get keywords word)
            phrase (conj phrase (or becomes word))
            wins? (and rules
                    (if rank
                      (> rank top-rank)
                      (nil? chosen)))]
        (if wins?
          (recur more phrase word (or rank top-rank))
          (recur more phrase chosen top-rank))))))

;; --- patterns and replies ------------------------------------------------

(defn- fits?
  "Does WORD fit ITEM, a word or a set of tags?"
  [keywords item word]
  (if (set? item)
    (some item (:tags (get keywords word)))
    (= item word)))

(defn- match
  "The words of PHRASE that each item of PATTERN matched, or nil. A 0 takes as few
   words as it can."
  [keywords [item & more :as pattern] phrase]
  (let [match-rest (fn [n]
                     (when-let [parts (match keywords more (drop n phrase))]
                       (cons (take n phrase) parts)))]
    (cond
      (empty? pattern) (when (empty? phrase) [])
      (= 0 item) (some match-rest (range (inc (count phrase))))
      (int? item) (when (<= item (count phrase)) (match-rest item))
      (empty? phrase) nil
      (fits? keywords item (first phrase)) (match-rest 1))))

(defn- assemble
  "The text of REPLY, its numbers replaced by the PARTS they stand for."
  [reply parts]
  (script/text-of
    (mapcat #(if (int? %) (nth parts (dec %)) [%]) reply)))

;; --- memory --------------------------------------------------------------

(def ^:private bcd-codes
  "The IBM 7094's 6-bit character codes, for the characters a word can have."
  (into {}
    (for [[first-code characters] [[0 "0123456789"] [12 "'"] [17 "ABCDEFGHI"]
                                   [33 "JKLMNOPQR"] [50 "STUVWXYZ"]]
          [offset character] (map-indexed vector characters)]
      [(str character) (+ first-code offset)])))

(def ^:private bcd-blank 48)

(defn memory-index
  "Which of the four memory rules, 0 to 3, for a phrase that ends in WORD.

   This is HASH.(WORD,2). A machine word held six characters, so the original
   hashed the last six or fewer: it squared their 36 bits, without the sign bit,
   and took two bits from the middle. A character the 7094 lacked counts here as
   a blank."
  [word]
  (let [last-cell (last (partition-all 6 (map str word)))
        codes (take 6 (concat (map #(get bcd-codes % bcd-blank) last-cell)
                        (repeat bcd-blank)))
        bits (bit-and (reduce #(+ (* 64 %1) %2) 0 codes)
               0x7ffffffff)
        ;; The square of all 35 bits is too long for an integer. Its top part
        ;; does not reach the two bits wanted, so leave that part out.
        high (bit-shift-right bits 18)
        low (bit-and bits 0x3ffff)
        square (+ (bit-shift-left (* high low) 19) (* low low))]
    (bit-and (bit-shift-right square 34) 3)))

(defn- remember
  "When the keyword is the script's memory keyword, save a reply for later."
  [{:keys [script] :as state} keyword phrase]
  (let [{:keys [keywords memory]} script]
    (if (= keyword (:keyword memory))
      (let [index (memory-index (last phrase))
            {:keys [pattern replies]} (nth (:rules memory) index)
            saved (assemble (first replies) (match keywords pattern phrase))]
        (-> state
          (update :memory conj saved)
          (update :trace assoc :memory-rule index :saved saved)))
      state)))

;; --- the answer ----------------------------------------------------------

(def ^:private no-match-replies
  "By :limit, for a keyword none of whose rules match. These are in the original's
   code, at NOMACH, not in the script."
  {1 "PLEASE CONTINUE"
   2 "HMMM"
   3 "GO ON , PLEASE"
   4 "I SEE"})

(defn- answer
  "Answer PHRASE by the first rule of KEYWORD that matches. Each rule gives its
   replies in turn, then starts over."
  [{:keys [script limit uses] :as state} keyword phrase]
  (let [keywords (:keywords script)]
    (loop [keyword keyword
           index 0]
      (let [{:keys [link pattern replies]} (get-in keywords [keyword :rules index])
            parts (when pattern (match keywords pattern phrase))]
        (cond
          link
          (recur link 0)

          parts
          (let [rule [keyword index]
                used (get uses rule 0)
                reply-index (mod used (count replies))]
            (-> state
              (assoc :reply (assemble (nth replies reply-index) parts))
              (assoc-in [:uses rule] (inc used))
              (update :trace assoc :branch :rule :rule rule :pattern pattern
                :reply-index reply-index)))

          pattern
          (recur keyword (inc index))

          :else
          (-> state
            (assoc :reply (get no-match-replies limit))
            (update :trace assoc :branch :no-rule-matches :last-keyword keyword)))))))

(defn- recall [{:keys [memory] :as state}]
  (-> state
    (assoc :reply (first memory) :memory (subvec memory 1))
    (update :trace assoc :branch :memory)))

(defn respond [{:keys [script limit memory] :as state} line]
  (let [{:keys [phrase keyword]} (scan (:keywords script) (words-of line))
        limit (if (= 4 limit) 1 (inc limit))
        state (assoc state
                :limit limit
                :trace {:line line :phrase phrase :keyword keyword :limit limit
                        :memory-size (count memory)})]
    (cond
      keyword (-> state
                (remember keyword phrase)
                (answer keyword phrase))
      (and (= 4 limit) (seq memory)) (recall state)
      :else (answer state :none phrase))))
