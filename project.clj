(defproject url-shortener "0.1.0-SNAPSHOT"
  :description "REST API для сокращения url-адресов"
  :url "https://github.com/yourusername/url-shortener"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.11.1"]
                 [ring/ring-core "1.10.0"]
                 [ring/ring-jetty-adapter "1.10.0"]
                 [ring/ring-json "0.5.1"]
                 [compojure "1.7.0"]
                 [org.clojure/data.json "2.4.0"]
                 [clj-http "3.12.3"]
                 [org.xerial/sqlite-jdbc "3.44.1.0"]
                 [org.clojure/java.jdbc "0.7.12"]]
  :main ^:skip-aot url-shortener.core
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})