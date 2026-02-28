(ns url-shortener.db
  (:require [clojure.java.jdbc :as jdbc]
            [clojure.string :as str]))

(def db-spec
  {:classname "org.sqlite.JDBC"
   :subprotocol "sqlite"
   :subname "url-shortener.db"})

(defn init-db
  []
  (try
    (jdbc/execute! db-spec
                   ["CREATE TABLE IF NOT EXISTS urls
                     (id INTEGER PRIMARY KEY AUTOINCREMENT,
                      short_url TEXT UNIQUE NOT NULL,
                      long_url TEXT NOT NULL,
                      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"])
    (catch Exception e
      (println "Ошибка инициализации БД:" (.getMessage e)))))

(defn generate-short-url
  []
  (let [chars "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        length 8]
    (apply str (repeatedly length #(rand-nth chars)))))

(defn create-short-url
  [long-url]
  (try
    (let [short-url (generate-short-url)]
      (jdbc/insert! db-spec :urls {:short_url short-url :long_url long-url})
      short-url)
    (catch Exception e
      (println "Ошибка создания короткого URL:" (.getMessage e))
      nil)))

(defn get-long-url
  [short-url]
  (try
    (let [result (jdbc/query db-spec
                             ["SELECT long_url FROM urls WHERE short_url = ?" short-url])]
      (some-> result first :long_url))
    (catch Exception e
      (println "Ошибка получения длинного URL:" (.getMessage e))
      nil)))

(defn update-url
  [short-url new-long-url]
  (try
    (let [result (jdbc/update! db-spec
                               :urls
                               {:long_url new-long-url}
                               ["short_url = ?" short-url])]
      (pos? (first result)))
    (catch Exception e
      (println "Ошибка обновления URL:" (.getMessage e))
      false)))

(defn delete-url
  [short-url]
  (try
    (let [result (jdbc/delete! db-spec :urls ["short_url = ?" short-url])]
      (pos? (first result)))
    (catch Exception e
      (println "Ошибка удаления URL:" (.getMessage e))
      false)))
