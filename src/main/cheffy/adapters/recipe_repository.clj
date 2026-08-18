(ns cheffy.adapters.recipe-repository
  (:require [com.stuartsierra.component :as component]
            [datomic.client.api :as d]
            [cheffy.ports.recipe-repository :as repository]))

(def recipe-pattern
  [:recipe/recipe-id
   :recipe/prep-time
   :recipe/display-name
   :recipe/image-url
   :recipe/public?
   :account/_favorite-recipes
   {:recipe/owner
    [:account/account-id
     :account/display-name]}
   {:recipe/steps
    [:step/step-id
     :step/description
     :step/sort-order]}
   {:recipe/ingredients
    [:ingredient/ingredient-id
     :ingredient/display-name
     :ingredient/amount
     :ingredient/measure
     :ingredient/sort-order]}])

(defrecord RecipeRepositoryAdapter [datomic]
  component/Lifecycle
  (start [this] this)
  (stop [this] this)

  repository/RecipeRepository
  (find-public-recipes [_]
    (let [db (d/db (:conn datomic))]
      (mapv first (d/q '[:find (pull ?e pattern)
                         :in $ pattern
                         :where [?e :recipe/public? true]]
                       db recipe-pattern))))

  (find-drafts [_ account-id]
    (let [db (d/db (:conn datomic))]
      (mapv first (d/q '[:find (pull ?e pattern)
                         :in $ ?account-id pattern
                         :where
                         [?owner :account/account-id ?account-id]
                         [?e :recipe/owner ?owner]
                         [?e :recipe/public? false]]
                       db account-id recipe-pattern)))))

(defn repository []
  (map->RecipeRepositoryAdapter {}))
