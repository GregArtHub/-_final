(ns url-shortener.server
  (:require [compojure.core :refer :all]
            [compojure.route :as route]
            [ring.middleware.json :refer [wrap-json-response wrap-json-body]]
            [ring.middleware.params :refer [wrap-params]]
            [ring.middleware.resource :refer [wrap-resource]]
            [ring.adapter.jetty :refer [run-jetty]]
            [ring.util.response :refer [response status file-response]]
            [url-shortener.db :as db]
            [clojure.data.json :as json]))

(defn handle-create
  [request]
  (try
    (let [{:strs [url]} (get request :body {})
          short-url (when url (db/create-short-url url))]
      (if short-url
        (-> (response {:short_url short-url})
            (status 201))
        (-> (response {:error "Не удалось создать короткий URL"})
            (status 500))))
    (catch Exception e
      (-> (response {:error (.getMessage e)})
          (status 500)))))

(defn handle-get
  [request]
  (try
    (let [short-url (get-in request [:params :short-url])
          long-url (when short-url (db/get-long-url short-url))]
      (if long-url
        (response {:long_url long-url})
        (-> (response {:error "Короткий URL не найден"})
            (status 404))))
    (catch Exception e
      (-> (response {:error (.getMessage e)})
          (status 500)))))

(defn handle-update
  [request]
  (try
    (let [short-url (get-in request [:params :short-url])
          {:strs [url]} (get request :body {})
          success (when (and short-url url) (db/update-url short-url url))]
      (if success
        (response {:status "OK"})
        (-> (response {:error "URL не найден"})
            (status 404))))
    (catch Exception e
      (-> (response {:error (.getMessage e)})
          (status 500)))))

(defn handle-delete
  [request]
  (try
    (let [short-url (get-in request [:params :short-url])
          success (when short-url (db/delete-url short-url))]
      (if success
        (response {:status "OK"})
        (-> (response {:error "URL не найден"})
            (status 404))))
    (catch Exception e
      (-> (response {:error (.getMessage e)})
          (status 500)))))

(defn handle-root
  "Обработка корневого маршрута - отображает информацию о API"
  [request]
  (response
   {:service "URL Shortener API"
    :version "1.0"
    :endpoints
    {:create {:method "POST"
              :path "/normal-url"
              :description "Создание короткого URL"
              :body {:url "string"}}
     :get {:method "GET"
           :path "/short-url"
           :query {:short-url "{short-url}"}
           :description "Получение длинного URL"}
     :update {:method "PUT"
              :path "/short-url/{short-url}/normal-url"
              :description "Обновление URL"
              :body {:url "string"}}
     :delete {:method "DELETE"
              :path "/short-url"
              :query {:short-url "{short-url}"}
              :description "Удаление URL"}}}))

(defroutes app-routes
  (GET "/" request (handle-root request))
  (POST "/normal-url" request (handle-create request))
  (GET "/short-url" request (handle-get request))
  (PUT "/short-url/:short-url/normal-url" request (handle-update request))
  (DELETE "/short-url" request (handle-delete request))
  (route/not-found (-> (response {:error "Not found"})
                       (status 404))))

(def app
  (-> app-routes
      (wrap-json-body {:keywords? false})
      wrap-json-response
      wrap-params
      (wrap-resource "public")))

(defn start-server
  [port]
  (println (str "Сервер запущен на http://localhost:" port))
  (println "\nДоступные эндпоинты:")
  (println "  GET  / - информация об API")
  (println "  POST /normal-url - создать короткий URL (body: {\"url\": \"https://...\"})")
  (println "  GET  /short-url?short-url=XXX - получить длинный URL")
  (println "  PUT  /short-url/XXX/normal-url - обновить URL (body: {\"url\": \"https://...\"})")
  (println "  DELETE /short-url?short-url=XXX - удалить URL")
  (println "\n" (str "Сервер ожидает запросы на порту " port))
  (run-jetty app {:port port :join? true}))
