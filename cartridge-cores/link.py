"""Bridge TGB Dual's two game subsystem to LibretroDroid's single byte source."""
from pathlib import Path
import sys
path = Path(sys.argv[1])
source = path.read_text()

def prepend(signature, code):
    global source
    marker = signature + '\n{'
    assert source.count(marker) == 1, signature
    source = source.replace(marker, marker + '\n' + code)

start = source.index('bool retro_load_game(const struct retro_game_info *info)')
end = source.index('bool retro_load_game_special(', start)
source = source[:start] + """
#include <vector>
#include <cstring>
static std::vector<unsigned char> combined;
static bool pendingLoad = false;

static void syncPair(bool restore) {
    size_t offset = 0;
    for (unsigned id : { RETRO_MEMORY_GAMEBOY_1_SRAM, RETRO_MEMORY_GAMEBOY_2_SRAM }) {
        size_t bytes = retro_get_memory_size(id);
        void *ram = retro_get_memory_data(id);
        if (ram && bytes && offset + bytes <= combined.size()) {
            if (restore) memcpy(ram, combined.data() + offset, bytes);
            else memcpy(combined.data() + offset, ram, bytes);
        }
        offset += bytes;
    }
}

bool retro_load_game(const struct retro_game_info *info) {
    if (!info || !info->data || info->size < 8) return false;
    auto data = static_cast<const unsigned char *>(info->data);
    if (memcmp(data, "LGB2", 4)) return false;
    uint32_t first = 0;
    memcpy(&first, data + 4, 4);
    if (first < 0x8000 || first > 8388608 || info->size < 8 + first + 0x8000 ||
        info->size - 8 - first > 8388608) return false;
    retro_game_info games[2] = {};
    games[0].data = data + 8;
    games[0].size = first;
    games[1].data = data + 8 + first;
    games[1].size = info->size - first - 8;
    if (!retro_load_game_special(RETRO_GAME_TYPE_GAMEBOY_LINK_2P, games, 2)) return false;
    combined.assign(retro_get_memory_size(RETRO_MEMORY_GAMEBOY_1_SRAM) +
                    retro_get_memory_size(RETRO_MEMORY_GAMEBOY_2_SRAM), 0);
    syncPair(false);
    pendingLoad = true;
    return true;
}

""" + source[end:]
prepend('void retro_run(void)', '    if (pendingLoad) { syncPair(true); pendingLoad = false; }')
prepend('void *retro_get_memory_data(unsigned id)', """
    if (id == RETRO_MEMORY_SAVE_RAM) {
        if (!pendingLoad) syncPair(false);
        return combined.empty() ? nullptr : combined.data();
    }""")
prepend('size_t retro_get_memory_size(unsigned id)', '    if (id == RETRO_MEMORY_SAVE_RAM) return combined.size();')
path.write_text(source)

# Derive the fractional audio sample count from the serialized RTC cycles.
# A process-local accumulator drifts when a guest joins on a different frame.
renderer = path.with_name("dmy_renderer.cpp")
code = renderer.read_text()
old = "static uint64_t s_audio_accum_cycles = 0;"
assert code.count(old) == 1
renderer.write_text(code.replace(old, "uint64_t s_audio_accum_cycles = ((uint64_t)rtc_cycle_accum * AUDIO_SAMPLE_RATE) % GB_CLOCKS_PER_SECOND;"))
