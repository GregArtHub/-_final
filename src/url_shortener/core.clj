(ns url-shortener.core
  (:gen-class)
  (:require [url-shortener.server :as server]
            [url-shortener.client :as client]
            [url-shortener.db :as db]))

(defn -main
  [& args]
  (try
    (db/init-db)
    (if (and args (first args))
      (do
        (println (str "Запуск сервера на порту " (first args)))
        (server/start-server (Integer/parseInt (first args))))
      (do
        (println "Запуск клиента URL Shortener")
        (client/start-client)))
    (catch Exception e
      (println "Ошибка при запуске:" (.getMessage e))
      (System/exit 1))))
