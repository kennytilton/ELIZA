(ns eliza.script
  "Reads an ELIZA script, such as ELIZA/src/ELIZA/tape.100, into Clojure data. It
   is pure Clojure, so it also runs outside the app.

   parse gives
     {:opening  the text ELIZA speaks first
      :keywords {\"MY\" {:becomes \"YOUR\"  ; replaces the keyword in the user's line
                       :rank 2          ; a higher rank wins; most have none
                       :tags #{\"FAMILY\"}
                       :rules [rule ...]}
                 :none {:rules [...]}}  ; for a line with no keyword
      :memory   {:keyword \"MY\" :rules [rule ...]}}

   A rule is {:pattern [...] :replies [[...] ...]}, or {:link \"WHAT\"}, which goes
   on with the rules of another keyword. In a pattern, 0 stands for any number of
   words, another number for just that many, and a set for one word that has any of
   those tags. In a reply, a number stands for the words that part of the pattern
   matched, counting from 1.

   The original also has word sets, (*SAD UNHAPPY). tape.100 has none, and they
   are not read here."
  (:require
    [clojure.string :as str]))

(def ^:private token-regex
  "A word, or one of the characters that the original's LETTER function keeps
   apart from words. The original's character set had no ? or !."
  #"[^\s=+\-.,$*/()?!]+|[=+\-.,$*/()?!]")

(defn tokens [text]
  (re-seq token-regex text))

(defn text-of
  "WORDS as text, with a space before each one except a comma or a period."
  [words]
  (str/replace (str/join " " words) #" ([.,])" (fn [[_ mark]] mark)))

;; --- lists ---------------------------------------------------------------

(defn- atom-of [token]
  (if (re-matches #"[0-9]+" token)
    #?(:cljd (int/parse token)
       :clj  (Long/parseLong token))
    token))

(defn- read-lists
  "The lists in TOKENS, as nested vectors."
  [tokens]
  (loop [[token & more] tokens
         open []
         items []]
    (case token
      nil items
      "(" (recur more (conj open items) [])
      ")" (recur more (pop open) (conj (peek open) items))
      (recur more open (conj items (atom-of token))))))

;; --- rules ---------------------------------------------------------------

(defn- tag-set
  "The tags in a list such as (/NOUN FAMILY)."
  [[_slash & tags]]
  (set tags))

(defn- pattern-of [items]
  (mapv #(if (vector? %) (tag-set %) %) items))

(defn- rule-of [[head & more]]
  (if (= "=" head)
    {:link (first more)}
    {:pattern (pattern-of head)
     :replies (vec more)}))

(defn- keyword-entry [items]
  (loop [entry {}
         [item & more :as items] items]
    (cond
      (empty? items) entry
      (= "=" item) (recur (assoc entry :becomes (first more)) (rest more))
      (= "DLIST" item) (recur (assoc entry :tags (tag-set (first more))) (rest more))
      (int? item) (recur (assoc entry :rank item) more)
      :else (assoc entry :rules (mapv rule-of items)))))

(defn- memory-rule
  "From one flat list: a pattern, an equals sign, and a reply."
  [items]
  (let [[pattern [_equals & reply]] (split-with #(not= "=" %) items)]
    {:pattern (pattern-of pattern)
     :replies [(vec reply)]}))

(defn- add-list [script [head & more]]
  (case head
    "NONE" (assoc-in script [:keywords :none] {:rules (mapv rule-of more)})
    "MEMORY" (assoc script :memory {:keyword (first more)
                                    :rules (mapv memory-rule (rest more))})
    (assoc-in script [:keywords head] (keyword-entry more))))

;; --- the script ----------------------------------------------------------

(defn- opening-of
  "The text in the first list, just as the script has it, but on one line."
  [text]
  (let [[_ opening] (re-find #"^\s*\(([^)]*)\)" text)]
    (str/replace opening #"\s*\n\s*" " ")))

(defn parse [text]
  (let [[_opening & lists] (read-lists (tokens text))]
    (reduce add-list
      {:opening (opening-of text) :keywords {}}
      ;; An empty list ends the script.
      (take-while seq lists))))
