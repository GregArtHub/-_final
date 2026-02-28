(ns url-shortener.client
  (:require [clj-http.client :as http]
            [url-shortener.cli :as cli]
            [clojure.data.json :as json]
            [clojure.string :as str]))

(def server-url "http://localhost:8888")

(defn handle-response
  [response action]
  (try
    (println "\nОтправка запроса...")
    (let [body (if (string? (:body response))
                 (json/read-str (:body response))
                 (:body response))]
      (case action
        :create (println "Ответ:" (get body "short_url" "Ошибка"))
        :show (println "Ответ:" (get body "long_url" "Ошибка"))
        (println "Ответ: OK")))
    (catch Exception e
      (println "Ответ: Ошибка -" (.getMessage e)))))

(defn handle-error
  [e default-message]
  (println "\nОтправка запроса...")
  (println "Ответ: Ошибка -" default-message))

(defn create-url
  []
  (let [long-url (cli/parse-create-input)]
    (when-not (str/blank? long-url)
      (try
        (let [response (http/post (str server-url "/normal-url")
                                  {:body (json/write-str {:url long-url})
                                   :content-type :json
                                   :accept :json
                                   :throw-exceptions false
                                   :socket-timeout 5000
                                   :connection-timeout 5000})]
          (if (= 201 (:status response))
            (handle-response response :create)
            (handle-error response "Ошибка сервера")))
        (catch Exception e
          (handle-error e "Не удалось подключиться к серверу"))))))

(defn show-url
  []
  (let [short-url (cli/parse-show-input)]
    (when-not (str/blank? short-url)
      (try
        (let [response (http/get (str server-url "/short-url")
                                 {:query-params {"short-url" short-url}
                                  :accept :json
                                  :throw-exceptions false
                                  :socket-timeout 5000
                                  :connection-timeout 5000})]
          (if (= 200 (:status response))
            (handle-response response :show)
            (handle-error response "URL не найден")))
        (catch Exception e
          (handle-error e "Не удалось подключиться к серверу"))))))

(defn update-url
  []
  (if-let [data (cli/parse-update-input)]
    (try
      (let [response (http/put (str server-url "/short-url/" (:short-url data) "/normal-url")
                               {:body (json/write-str {:url (:long-url data)})
                                :content-type :json
                                :accept :json
                                :throw-exceptions false
                                :socket-timeout 5000
                                :connection-timeout 5000})]
        (if (= 200 (:status response))
          (handle-response response :update)
          (handle-error response "URL не найден")))
      (catch Exception e
        (handle-error e "Не удалось подключиться к серверу")))
    (println "\nОшибка: Неверный формат ввода. Используйте: короткий_url новый_url")))

(defn delete-url
  []
  (let [short-url (cli/parse-delete-input)]
    (when-not (str/blank? short-url)
      (try
        (let [response (http/delete (str server-url "/short-url")
                                    {:query-params {"short-url" short-url}
                                     :accept :json
                                     :throw-exceptions false
                                     :socket-timeout 5000
                                     :connection-timeout 5000})]
          (if (= 200 (:status response))
            (handle-response response :delete)
            (handle-error response "URL не найден")))
        (catch Exception e
          (handle-error e "Не удалось подключиться к серверу"))))))

(defn start-client
  []
  (loop []
    (cli/print-menu)
    (let [choice (read-line)]
      (case choice
        "1" (do (create-url) (recur))
        "2" (do (show-url) (recur))
        "3" (do (update-url) (recur))
        "4" (do (delete-url) (recur))
        "5" (println "\nДо свидания!")
        (do (println "\nНеверный выбор. Пожалуйста, выберите 1-5.")
            (recur))))))
