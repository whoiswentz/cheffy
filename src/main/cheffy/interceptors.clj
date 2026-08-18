(ns cheffy.interceptors
  (:require [io.pedestal.interceptor :refer [interceptor]]))

(defn inject-dependencies
  [deps]
  (interceptor
    {:name  ::inject-dependencies
     :enter #(update % :request merge deps)}))