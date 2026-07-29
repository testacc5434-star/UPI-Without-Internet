package com.demo.upimesh.controller.api;

import com.demo.upimesh.domain.dto.WalletLoadRequest;
import com.demo.upimesh.domain.dto.WalletPayRequest;
import com.demo.upimesh.domain.entity.Account;
import com.demo.upimesh.domain.entity.Transaction;
import com.demo.upimesh.service.wallet.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    @Autowired private WalletService wallet;

    @PostMapping("/load")
    public ResponseEntity<Account> load(@RequestBody WalletLoadRequest req) {
        return ResponseEntity.ok(wallet.loadWallet(req.vpa, req.amount));
    }

    @PostMapping("/pay")
    public ResponseEntity<Transaction> pay(@RequestBody WalletPayRequest req) throws Exception {
        return ResponseEntity.ok(wallet.payFromWallet(
                req.senderVpa, req.receiverVpa, req.amount, req.pin));
    }

    @GetMapping("/sync/{vpa}")
    public ResponseEntity<Map<String, Object>> sync(@PathVariable String vpa) {
        // Placeholder for Android offline sync — returns wallet balance snapshot
        return ResponseEntity.ok(Map.of("vpa", vpa, "status", "ok"));
    }
}
