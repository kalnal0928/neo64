package com.example.neo64

class HangulAutomata {    private var state = State.START
    private var cho: Char? = null
    private var jun: Char? = null
    private var jon: Char? = null
    private var lastChar: Char? = null

    private val choTable = charArrayOf('ㄱ', 'ㄲ', 'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅃ', 'ㅅ', 'ㅆ', 'ㅇ', 'ㅈ', 'ㅉ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ')
    private val junTable = charArrayOf('ㅏ', 'ㅐ', 'ㅑ', 'ㅒ', 'ㅓ', 'ㅔ', 'ㅕ', 'ㅖ', 'ㅗ', 'ㅘ', 'ㅙ', 'ㅚ', 'ㅛ', 'ㅜ', 'ㅝ', 'ㅞ', 'ㅟ', 'ㅠ', 'ㅡ', 'ㅢ', 'ㅣ')
    private val jonTable = charArrayOf(' ', 'ㄱ', 'ㄲ', 'ㄳ', 'ㄴ', 'ㄵ', 'ㄶ', 'ㄷ', 'ㄹ', 'ㄺ', 'ㄻ', 'ㄼ', 'ㄽ', 'ㄾ', 'ㄿ', 'ㅀ', 'ㅁ', 'ㅂ', 'ㅄ', 'ㅅ', 'ㅆ', 'ㅇ', 'ㅈ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ')

    enum class State {
        START,
        CHO,
        JUN,
        JON
    }

    fun commit(char: Char): String {
        if (lastChar == char) {
            val newChar = when (lastChar) {
                'ㄱ' -> if(char == 'ㄱ') 'ㅋ' else null
                'ㅋ' -> if(char == 'ㅋ') 'ㄲ' else null
                'ㄷ' -> if(char == 'ㄷ') 'ㅌ' else null
                'ㅌ' -> if(char == 'ㅌ') 'ㄸ' else null
                'ㅈ' -> if(char == 'ㅈ') 'ㅊ' else null
                'ㅊ' -> if(char == 'ㅊ') 'ㅉ' else null
                'ㅅ' -> if(char == 'ㅅ') 'ㅆ' else null
                'ㅏ' -> if(char == 'ㅏ') 'ㅑ' else null
                'ㅓ' -> if(char == 'ㅓ') 'ㅕ' else null
                'ㅗ' -> if(char == 'ㅗ') 'ㅛ' else null
                'ㅜ' -> if(char == 'ㅜ') 'ㅠ' else null
                else -> null
            }
            if (newChar != null) {
                if(isCho(newChar)) cho = newChar else if(isJun(newChar)) jun = newChar
                lastChar = newChar
                return makeHangul()
            }
        }

        if (isJun(char)) {
            val newJun = combineJun(jun, char)
            if (newJun != null) {
                jun = newJun
                lastChar = char
                return makeHangul()
            }
        }

        when (state) {
            State.START -> {
                if (isCho(char)) {
                    cho = char
                    state = State.CHO
                } else if (isJun(char)) {
                    jun = char
                    state = State.JUN
                }
            }
            State.CHO -> {
                if (isJun(char)) {
                    jun = char
                    state = State.JUN
                } else if (isCho(char)) {
                    val newCho = combineCho(cho, char)
                    if (newCho != null) {
                        cho = newCho
                    } else {
                        clear()
                        cho = char
                    }
                }
            }
            State.JUN -> {
                if (isJon(char)) {
                    jon = char
                    state = State.JON
                } else if (isJun(char)) {
                    val newJun = combineJun(jun, char)
                    if (newJun != null) {
                        jun = newJun
                    } else {
                        clear()
                        if (isCho(char)) {
                            cho = char
                            state = State.CHO
                        } else if (isJun(char)) {
                            jun = char
                            state = State.JUN
                        }
                    }
                }
            }
            State.JON -> {
                val newJon = combineJon(jon, char)
                if (newJon != null) {
                    jon = newJon
                } else {
                    clear()
                    if (isCho(char)) {
                        cho = char
                        state = State.CHO
                    } else if (isJun(char)) {
                        jun = char
                        state = State.JUN
                    }
                }
            }
        }
        lastChar = char
        return makeHangul()
    }

    fun makeDoubleConsonant(): String {
        if (state == State.CHO && cho != null) {
            val newCho = when (cho) {
                'ㄱ' -> 'ㄲ'
                'ㄷ' -> 'ㄸ'
                'ㅂ' -> 'ㅃ'
                'ㅅ' -> 'ㅆ'
                'ㅈ' -> 'ㅉ'
                else -> null
            }
            if (newCho != null) {
                cho = newCho
            }
        }
        return makeHangul()
    }

    fun delete(): String {
        when {
            jon != null -> jon = null
            jun != null -> jun = null
            cho != null -> cho = null
        }
        return makeHangul()
    }

    fun clear() {
        state = State.START
        cho = null
        jun = null
        jon = null
        lastChar = null
    }

    private fun makeHangul(): String {
        if (cho == null && jun == null) return ""
        if (jun == null) return cho.toString()
        if (cho == null) return jun.toString()

        val choIndex = choTable.indexOf(cho!!)
        val junIndex = junTable.indexOf(jun!!)
        val jonIndex = if (jon == null) 0 else jonTable.indexOf(jon!!)

        val unicode = 0xAC00 + (choIndex * 21 * 28) + (junIndex * 28) + jonIndex
        return unicode.toChar().toString()
    }

    private fun isCho(char: Char) = choTable.contains(char)
    private fun isJun(char: Char) = junTable.contains(char)
    private fun isJon(char: Char) = jonTable.contains(char)

    private fun combineCho(c1: Char?, c2: Char): Char? {
        if (c1 == 'ㄱ' && c2 == 'ㄱ') return 'ㄲ'
        if (c1 == 'ㄷ' && c2 == 'ㄷ') return 'ㄸ'
        if (c1 == 'ㅂ' && c2 == 'ㅂ') return 'ㅃ'
        if (c1 == 'ㅅ' && c2 == 'ㅅ') return 'ㅆ'
        if (c1 == 'ㅈ' && c2 == 'ㅈ') return 'ㅉ'
        return null
    }

    private fun combineJun(c1: Char?, c2: Char): Char? {
        if ((c1 == 'ㅗ' && c2 == 'ㅏ') || (c1 == 'ㅏ' && c2 == 'ㅗ')) return 'ㅘ'
        if ((c1 == 'ㅜ' && c2 == 'ㅓ') || (c1 == 'ㅓ' && c2 == 'ㅜ')) return 'ㅝ'
        if ((c1 == 'ㅏ' && c2 == 'ㅣ') || (c1 == 'ㅣ' && c2 == 'ㅏ')) return 'ㅐ'
        if ((c1 == 'ㅓ' && c2 == 'ㅣ') || (c1 == 'ㅣ' && c2 == 'ㅓ')) return 'ㅔ'
        if ((c1 == 'ㅗ' && c2 == 'ㅣ') || (c1 == 'ㅣ' && c2 == 'ㅗ')) return 'ㅚ'
        if ((c1 == 'ㅜ' && c2 == 'ㅣ') || (c1 == 'ㅣ' && c2 == 'ㅜ')) return 'ㅟ'
        return null
    }

    private fun combineJon(c1: Char?, c2: Char): Char? {
        if (c1 == 'ㄱ' && c2 == 'ㅅ') return 'ㄳ'
        if (c1 == 'ㄴ' && c2 == 'ㅈ') return 'ㄵ'
        if (c1 == 'ㄴ' && c2 == 'ㅎ') return 'ㄶ'
        if (c1 == 'ㄹ' && c2 == 'ㄱ') return 'ㄺ'
        if (c1 == 'ㄹ' && c2 == 'ㅁ') return 'ㄻ'
        if (c1 == 'ㄹ' && c2 == 'ㅂ') return 'ㄼ'
        if (c1 == 'ㄹ' && c2 == 'ㅅ') return 'ㄽ'
        if (c1 == 'ㄹ' && c2 == 'ㅌ') return 'ㄾ'
        if (c1 == 'ㄹ' && c2 == 'ㅍ') return 'ㄿ'
        if (c1 == 'ㄹ' && c2 == 'ㅎ') return 'ㅀ'
        if (c1 == 'ㅂ' && c2 == 'ㅅ') return 'ㅄ'
        return null
    }
}