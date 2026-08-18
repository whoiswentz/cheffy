(ns cheffy.core.recipes
  (:require [cheffy.ports.recipe-repository :as repository]))

(defn list-recipes
  "Returns all public recipes and, if an account-id is provided, 
  the draft recipes for that account."
  [repository account-id]
  (let [public-recipes (repository/find-public-recipes repository)]
    (if account-id
      (let [drafts (repository/find-drafts repository account-id)]
        {:public public-recipes
         :drafts drafts})
      {:public public-recipes})))
