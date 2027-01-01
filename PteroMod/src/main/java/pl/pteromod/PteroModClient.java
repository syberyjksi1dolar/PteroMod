package pl.pteromod;

import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

public final class PteroModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Map<Item, String> descriptions = Map.ofEntries(
                Map.entry(PteroMod.BUG_NET, "item.pteromod.bug_net.description"),
                Map.entry(PteroMod.KANAPKA, "item.pteromod.kanapka.description"),
                Map.entry(PteroMod.LACIEK, "item.pteromod.laciek.description"),
                Map.entry(PteroMod.MEDAL, "item.pteromod.medal.description"),
                Map.entry(PteroMod.TURBO_NEMOS, "item.pteromod.turbo_nemos.description"),
                Map.entry(PteroMod.PIORUN_WLADCY, "item.pteromod.piorun_wladcy.description"),
                Map.entry(PteroMod.SKARBONKA, "item.pteromod.skarbonka.description"),
                Map.entry(PteroMod.MAKARON_WODNY, "item.pteromod.makaron_wodny.description"),
                Map.entry(PteroMod.LAPTOP, "item.pteromod.laptop.description"),
                Map.entry(PteroMod.PAD_PS5, "item.pteromod.pad_ps5.description"),
                Map.entry(PteroMod.MIKROSKOP, "item.pteromod.mikroskop.description"),
                Map.entry(PteroMod.ZIEMIA, "item.pteromod.ziemia.description"),
                Map.entry(PteroMod.SIEKIERA_PTERODAKTYLA, "item.pteromod.siekiera_pterodaktyla.description"),
                Map.entry(PteroMod.BALONIK, "item.pteromod.balonik.description"),
                Map.entry(PteroMod.NIEBIESKA_BUTELKA, "item.pteromod.niebieska_butelka.description"),
                Map.entry(PteroMod.CZASZKA_SZCZESCIA, "item.pteromod.czaszka_szczescia.description"),
                Map.entry(PteroMod.BOMBA_MIKOLAJA, "item.pteromod.bomba_mikolaja.description"),
                Map.entry(PteroMod.SWIATECZNY_BARSZCZ, "item.pteromod.swiateczny_barszcz.description"),
                Map.entry(PteroMod.SWIATECZNY_PIERNIK, "item.pteromod.swiateczny_piernik.description"),
                Map.entry(PteroMod.SWIATECZNA_ROZGA, "item.pteromod.swiateczna_rozga.description"),
                Map.entry(PteroMod.LODOWY_MIECZ, "item.pteromod.lodowy_miecz.description"),
                Map.entry(PteroMod.NAPOJ_WODY, "item.pteromod.napoj_wody.description"),
                Map.entry(PteroMod.ROZOWA_MIKSTURA, "item.pteromod.rozowa_mikstura.description"),
                Map.entry(PteroMod.PIONEK_SZACHOWY, "item.pteromod.pionek_szachowy.description"),
                Map.entry(PteroMod.BANAN, "item.pteromod.banan.description"),
                Map.entry(PteroMod.MANDARYNKA, "item.pteromod.mandarynka.description"),
                Map.entry(PteroMod.PREZENT_SWiateczny, "item.pteromod.prezent_swiateczny.description"),
                Map.entry(PteroMod.BUGI_BOMBA, "item.pteromod.bugi_bomba.description"),
                Map.entry(PteroMod.KAPSULA_CZASU, "item.pteromod.kapsula_czasu.description"),
                Map.entry(PteroMod.USUWACZ_PAJEczyn, "item.pteromod.usuwacz_pajeczyn.description"),
                Map.entry(PteroMod.DODAWACZ_PAJEczyn, "item.pteromod.dodawacz_pajeczyn.description"),
                Map.entry(PteroMod.SZCZESLIWA_LATARNIA, "item.pteromod.szczesliwa_latarnia.description"),
                Map.entry(PteroMod.ULTRA_ELYTRA, "item.pteromod.ultra_elytra.description")
        );

        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            String translationKey = descriptions.get(stack.getItem());
            if (translationKey != null) {
                lines.add(Component.translatable(translationKey).withStyle(ChatFormatting.GRAY));
            }
        });
    }
}
