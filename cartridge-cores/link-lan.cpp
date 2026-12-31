#include "libretro.h"
#include "netplay.h"
#include <sys/wait.h>
#include <unistd.h>
using namespace libretrodroid;
static Netplay *room;

#include <cassert>
#include <cstdio>
#include <cstring>
#include <vector>

static unsigned frames;
int main() {
    const int port = 41000 + getpid() % 15000;
    pid_t child = fork();
    assert(child >= 0);
    Netplay network;
    room = &network;
    retro_set_environment([](unsigned type, void*) { return type == RETRO_ENVIRONMENT_SET_PIXEL_FORMAT; });
    retro_set_video_refresh([](const void*,unsigned w,unsigned h,size_t) { frames++; assert(w*h == 2*160*144); });
    retro_set_input_poll([]{});
    retro_set_input_state([](unsigned port,unsigned device,unsigned index,unsigned id)->int16_t { return room->inputState(port,device,index,id); });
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
    save[0] = child ? 77 : 11;
    save[8192] = child ? 33 : 12;
    for (int i=0; i<5; ++i) retro_run();
    Netplay::Core core;
    core.serialize = [] {
        std::vector<int8_t> state(retro_serialize_size());
        assert(retro_serialize(state.data(), state.size()));
        return state;
    };
    core.unserialize = [](const std::vector<int8_t>& data) { return retro_unserialize(data.data(),data.size()); };
    core.readSram = [] {
        auto bytes = static_cast<int8_t*>(retro_get_memory_data(0));
        return std::vector<int8_t>(bytes, bytes+retro_get_memory_size(0));
    };
    core.writeSram = [](const std::vector<int8_t>& data) {
        assert(data.size()==retro_get_memory_size(0));
        memcpy(retro_get_memory_data(0), data.data(), data.size());
    };
    core.ramHash = [&] {
        auto data = core.serialize();
        return Netplay::hash(data.data(),data.size());
    };
    core.sampleLocal = [child] { NetplayPad pad{}; pad.buttons = child ? 1 : 2; return pad; };
    if (child) network.host(port,"tgb2/probe");
    else { usleep(150000); network.join("127.0.0.1",port,"tgb2/probe"); }
    int synced=0;
    for (int tries=0;tries<8000 && synced<260;tries++) {
        if (network.beforeFrame(core)) {
            if (network.overridesInput() && ++synced > 30) {
                assert(network.inputState(0,1,0,0));
                assert(network.inputState(1,1,0,1));
            }
            retro_run();
            network.afterFrame(core);
        }
        usleep(1000);
    }
    assert(synced==260);
    auto ram=core.readSram();
    assert(ram[0]==77 && ram[8192]==33 && ram[1]==0x42 && ram[8193]==0x41);
    assert(!network.info().desyncFrame);
    if (child) {
        int status;
        assert(waitpid(child,&status,0)==child && WIFEXITED(status) && WEXITSTATUS(status)==0);
        puts("OK: dual link, two peers, 260 synchronized frames, host save and P2 input");
    }
    network.stop();
    retro_unload_game();
    retro_deinit();
}
