(ns url-shortener.cli
  (:require [clojure.string :as str]))

(defn clear-screen
  []
  (print "\u001b[2J\u001b[0;0H")
  (flush))

(defn print-menu
  []
  (println "\n=== URL Shortener ===")
  (println "1. Создать")
  (println "2. Показать")
  (println "3. Изменить")
  (println "4. Удалить")
  (println "5. Выйти")
  (print "\nВыберите действие (1-5): ")
  (flush))

(defn get-user-input
  [prompt]
  (print prompt)
  (flush)
  (str/trim (read-line)))

(defn parse-create-input
  []
  (get-user-input "Введите обычный URL для сокращения: "))

(defn parse-show-input
  []
  (get-user-input "Введите короткий URL: "))

(defn parse-update-input
  []
  (let [input (get-user-input "Введите короткий URL и новый обычный URL (через пробел): ")
        parts (str/split input #"\s+" 2)]
    (when (= (count parts) 2)
      {:short-url (first parts) :long-url (second parts)})))

(defn parse-delete-input
  []
  (get-user-input "Введите короткий URL: "))
