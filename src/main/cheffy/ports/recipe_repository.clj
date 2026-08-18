(ns cheffy.ports.recipe-repository)

(defprotocol RecipeRepository
  (find-public-recipes [this]
    "Returns a list of all public recipes")
  (find-drafts [this account-id]
    "Returns a list of draft recipes for a given account-id"))
