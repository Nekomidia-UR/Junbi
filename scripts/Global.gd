extends Node
class_name Global

enum Scenes { MAIN, DEBUG, CHARTSELECT }

static var scenes: Dictionary = {
	Scenes.MAIN: "res://scenes/main_menu.tscn",
	Scenes.DEBUG: "res://scenes/debug.tscn",
	Scenes.CHARTSELECT: "res://scenes/chart_select.tscn"
} 
