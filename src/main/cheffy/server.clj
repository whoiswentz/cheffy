(ns cheffy.server
  (:require [com.stuartsierra.component :as component]
            [clojure.edn :as edn]
            [cheffy.adapters.api-server :as api-server]
            [cheffy.adapters.recipe-repository :as recipe-repository]
            [cheffy.adapters.datomic :as datomic]))

(defn create-system
  [config]
  (component/system-map
    :config config
    :datomic (datomic/connection (:database config))
    :recipe-repository (component/using
                         (recipe-repository/repository)
                         [:datomic])
    :api-server (component/using
                  (api-server/service (:service-map config))
                  [:recipe-repository])))

(defn -main
  [config-file]
  (let [config (-> config-file
                   (slurp)
                   (edn/read-string))
        system (component/start (create-system config))]
    (.addShutdownHook (Runtime/getRuntime)
                      (Thread. ^Runnable #(component/stop system)))
    system))
