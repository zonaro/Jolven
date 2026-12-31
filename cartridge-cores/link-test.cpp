#include "libretro.h"
#include <cassert>
#include <cstdio>
#include <cstring>
#include <vector>

static unsigned frames;
int main() {
    retro_set_environment([](unsigned type, void*) { return type == RETRO_ENVIRONMENT_SET_PIXEL_FORMAT; });
    retro_set_video_refresh([](const void*,unsigned w,unsigned h,size_t) { frames++; assert(w*h == 2*160*144); });
    retro_set_input_poll([]{});
    retro_set_input_state([](unsigned,unsigned,unsigned,unsigned)->int16_t { return 0; });
    retro_set_audio_sample_batch([](const int16_t*,size_t n){return n;});
    retro_init();
    std::vector<unsigned char> pair(8+65536,0);
    retro_game_info info{};
    info.data=pair.data();
    info.size=pair.size();
    assert(!retro_load_game(&info));
    memcpy(pair.data(),"LGB2",4);
    pair[5]=128;
    for (int i=0;i<2;i++) {
        auto rom=pair.data()+8+i*32768;
        // Independent test cartridges. P1 clocks the transfer, P2 listens.
        unsigned char program[] = {
            0x3e,0x0a,0xea,0x00,0x00, // enable cartridge RAM
            0x3e,(unsigned char)(0x41+i),0xe0,0x01, // SB
            0x3e,(unsigned char)(i ? 0x80 : 0x81),0xe0,0x02, // SC
            0xf0,0x01,0xea,0x01,0xa0,0x18,0xf9 // mirror received byte at A001
        };
        memcpy(rom+0x100,program,sizeof(program));
        rom[0x147]=3;
        rom[0x149]=2;
        rom[0x134]='A'+i;
        for (int j=0x134;j<0x14d;j++) rom[0x14d]-=rom[j]+1;
    }
    assert(retro_load_game(&info));
    assert(retro_get_memory_size(0)==16384);
    auto save=static_cast<unsigned char*>(retro_get_memory_data(0));
    save[0]=77; save[8192]=33;
    for(int i=0;i<5;i++)retro_run();
    assert(frames);
    auto left=static_cast<unsigned char*>(retro_get_memory_data(256));
    auto right=static_cast<unsigned char*>(retro_get_memory_data(768));
    assert(left[0]==77 && right[0]==33);
    assert(left[1]==0x42 && right[1]==0x41);
    right[0]=22;
    save=static_cast<unsigned char*>(retro_get_memory_data(0));
    assert(save[0]==77 && save[8192]==22);
    std::vector<unsigned char> snapshot(retro_serialize_size());
    assert(!snapshot.empty() && retro_serialize(snapshot.data(),snapshot.size()));
    left[0]=0; right[0]=0;
    assert(retro_unserialize(snapshot.data(),snapshot.size()));
    save=static_cast<unsigned char*>(retro_get_memory_data(0));
    assert(save[0]==77 && save[8192]==22);
    retro_unload_game();
    retro_deinit();
    printf("OK: %u dual frames, serial exchange, SRAM round trip\n",frames);
}
