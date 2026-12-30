#!/usr/bin/env bb
(ns babashka-files.passing
  "Examples of the rules in Babashka files.")

(defn greeting
  "Return a greeting for `person`."
  [person]
  (str "Hello " person))
