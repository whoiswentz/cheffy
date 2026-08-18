(ns cheffy.adapters.datomic
  (:require [clojure.edn :as edn]
            [clojure.java.io :as io]
            [com.stuartsierra.component :as component]
            [datomic.client.api :as d]
            [io.pedestal.environment :refer [dev-mode?]]
            [cheffy.ports.recipe-repository :as repository]))

(defn ident-has-attr?
  [db ident attr]
  (contains? (d/pull db {:eid ident :selector '[*]}) attr))

(defn load-dataset
  [conn]
  (let [db (d/db conn)
        tx #(d/transact conn {:tx-data %})]
    (when-not (ident-has-attr? db :account/account-id :db/ident)
      (tx (-> (io/resource "cheffy/schema.edn") (slurp) (edn/read-string)))
      (tx (-> (io/resource "cheffy/seed.edn") (slurp) (edn/read-string))))))

(defrecord DatomicConnection [config conn]
  component/Lifecycle

  (start [component]
    (let [db-name (select-keys config [:db-name])
          client (d/client (select-keys config [:server-type :storage-dir :system]))
          _ (d/create-database client db-name)
          conn (d/connect client db-name)]
      (when (dev-mode?)
        (load-dataset conn))
      (assoc component :conn conn)))

  (stop [component]
    (when (= (:server-type config) :datomic-local)
      (when-let [release-db (requiring-resolve 'datomic.local/release-db)]
        (release-db (select-keys config [:system :db-name :mem]))))
    (assoc component :conn nil)))

(defn connection
  [config]
  (map->DatomicConnection {:config config}))
