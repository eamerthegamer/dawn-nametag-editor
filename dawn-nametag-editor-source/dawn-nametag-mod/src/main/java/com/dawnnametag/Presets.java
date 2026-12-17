package com.dawnnametag;

/** Same gradient presets as the HTML tool. Format: "Name|#hex,#hex,..." */
public final class Presets {
	public static final String[] ALL = {
		"Sunset|#FF5E62,#FF9966",
		"Ocean|#00C6FF,#0072FF",
		"Bubblegum|#FF7AB8,#B87AFF",
		"Mint|#38EF7D,#11998E",
		"Peach|#FFB88C,#DE6262",
		"Lavender|#C471F5,#FA71CD",
		"Cherry|#EB3349,#F45C43",
		"Lemonade|#FDFC47,#24FE41",
		"Gold|#F7971E,#FFD200",
		"Cotton sky|#A1C4FD,#C2E9FB",
		"Royal|#141E30,#243B55",
		"Toxic|#B8FF00,#00B09B",
		"Dawn|#FF6A88,#FF99AC,#FFD36A",
		"Aurora|#00F5A0,#00D9F5,#7A5CFF",
		"Fire|#F12711,#F5AF19,#FFF176",
		"Candy|#FF7AB8,#FFFFFF,#6AB8FF",
		"Vaporwave|#FF71CE,#B967FF,#01CDFE",
		"Citrus|#FF9A00,#FFD200,#B6F36B",
		"Ember|#200122,#6F0000,#FF6A00",
		"Meadow|#0F9B0F,#7CD67C,#E8FFD0",
		"Lagoon|#00C9FF,#92FE9D,#F9FFC4",
		"Plum sunset|#8E2DE2,#E0409A,#FFC371",
		"Arctic|#FFFFFF,#8FD3FF,#2B5CE6",
		"Strawberry cream|#FF9FB2,#FFFFFF,#FF5C8A",
		"Tropical|#FF5E62,#FFC371,#7AFFC8,#00B4DB",
		"Galaxy|#0F0C29,#302B63,#8E2DE2,#FF6AD5",
		"Spring|#FFF176,#B6F36B,#38EF7D,#00C6FF",
		"Berry|#FF2E63,#C2185B,#7B1FA2,#3F1D8F",
		"Daybreak|#FF512F,#F09819,#FFE259,#FFFFFF",
		"Cyberpunk|#FF00C8,#7A00FF,#00C8FF,#00FF9C",
		"Autumn|#7F1D1D,#D9480F,#F59F00,#FFE066",
		"Reef|#0077B6,#00B4D8,#90E0EF,#CAF0F8",
		"Retro|#FF595E,#FFCA3A,#8AC926,#1982C4",
		"Cotton candy|#FFB3D9,#FFFFFF,#B3E5FF,#E0B3FF",
		"Emerald|#004D40,#00897B,#4DB6AC,#B2DFDB",
		"Blood moon|#1A0000,#7A0000,#D62828,#F77F00",
		"Pastel rainbow|#FFADAD,#FFD6A5,#FDFFB6,#CAFFBF,#9BF6FF",
		"Neon|#FF00C8,#FF7A00,#FFEE00,#00FF85,#00C8FF",
		"Twilight|#FFD36A,#FF7A6A,#C2478F,#6A3FA0,#1F2A6B",
		"Ice|#FFFFFF,#D6F3FF,#8FD3FF,#4A9BFF,#2B5CE6",
		"Rainbow|#FF4D4D,#FFE94D,#5CE65C,#4DC3FF,#E65CFF",
		"Sunset strip|#3D1C56,#C2185B,#FF5E62,#FF9966,#FFE29A",
		"Candy shop|#FF6B9D,#FFA45B,#FFE66D,#7AE7C7,#6BA3FF",
		"Deep sea|#03045E,#0077B6,#00B4D8,#90E0EF,#CAF0F8",
		"Lava|#1A0000,#7A0000,#E63946,#FF9F1C,#FFF3B0",
		"Forest|#0B3D20,#1E7B3A,#52B788,#B7E4C7,#F1FAEE",
		"Chrome|#2B2B2B,#7A7A7A,#EDEDED,#9AA5B1,#3B4252",
		"Cosmic|#0B0C2A,#3A0CA3,#7209B7,#F72585,#FFBE0B"
	};

	public static String name(int i) { return ALL[i].split("\\|")[0]; }

	public static String[] colors(int i) { return ALL[i].split("\\|")[1].toLowerCase().split(","); }

	private Presets() {}
}
