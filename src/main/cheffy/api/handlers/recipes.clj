(ns cheffy.api.handlers.recipes
  (:require [cheffy.core.recipes :as core]
            [ring.util.response :as rr]))

(defn list-recipes-handler
  [request]
  (let [repository (:recipe-repository request)
        account-id (get-in request [:headers "authorization"])]
    (rr/response (core/list-recipes repository account-id))))

(def list-recipes
  list-recipes-handler)
