package com.example.lap7 // ĐÂY LÀ DÒNG QUAN TRỌNG NHẤT ĐỂ APP KHÔNG BỊ VĂNG

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

// 1. Dữ liệu khuôn mẫu Sinh viên
data class SinhVien(
    val id: String = "",
    val ten: String = "",
    val mssv: String = ""
)

class MainActivity : ComponentActivity() {

    val db = Firebase.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF1976D2),
                    secondary = Color(0xFF42A5F5),
                    error = Color(0xFFE53935)
                )
            ) {
                AppQuanLySinhVienStyled()
            }
        }
    }

    @Composable
    fun AppQuanLySinhVienStyled() {
        var danhSachSV by remember { mutableStateOf(listOf<SinhVien>()) }
        var ten by remember { mutableStateOf("") }
        var mssv by remember { mutableStateOf("") }
        var idDangSua by remember { mutableStateOf("") }

        // TÍNH NĂNG MỚI: Biến lưu trữ sinh viên đang được chọn để xem chi tiết
        var sinhVienXemChiTiet by remember { mutableStateOf<SinhVien?>(null) }

        // ĐỌC dữ liệu Real-time
        LaunchedEffect(Unit) {
            db.collection("SinhVien").addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val list = snapshot.documents.map { doc ->
                        SinhVien(
                            id = doc.id,
                            ten = doc.getString("ten") ?: "",
                            mssv = doc.getString("mssv") ?: ""
                        )
                    }
                    danhSachSV = list
                }
            }
        }

        // GIAO DIỆN CHÍNH
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "QUẢN LÝ SINH VIÊN",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Khu vực nhập liệu
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (idDangSua.isEmpty()) "Thêm Sinh viên Mới" else "Chỉnh sửa Thông tin",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextFieldWithIcon(value = ten, onValueChange = { ten = it }, label = "Tên đầy đủ", icon = Icons.Default.AccountCircle)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextFieldWithIcon(value = mssv, onValueChange = { mssv = it }, label = "Mã số Sinh viên", icon = Icons.Default.Badge)
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (ten.isNotBlank() && mssv.isNotBlank()) {
                                val data = hashMapOf("ten" to ten, "mssv" to mssv)
                                if (idDangSua.isEmpty()) {
                                    db.collection("SinhVien").add(data)
                                } else {
                                    db.collection("SinhVien").document(idDangSua).set(data)
                                    idDangSua = ""
                                }
                                ten = ""
                                mssv = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(25.dp)
                    ) {
                        Icon(
                            imageVector = if (idDangSua.isEmpty()) Icons.Default.Add else Icons.Default.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp).padding(end = 8.dp)
                        )
                        Text(if (idDangSua.isEmpty()) "THÊM MỚI" else "CẬP NHẬT")
                    }
                }
            }

            Text(
                text = "Danh sách Sinh viên (${danhSachSV.size})",
                style = MaterialTheme.typography.titleLarge,
                color = Color.DarkGray,
                modifier = Modifier.align(Alignment.Start).padding(bottom = 8.dp, top = 8.dp)
            )

            // Danh sách hiển thị
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(danhSachSV) { sv ->
                    SinhVienCardStyled(
                        sv = sv,
                        // TÍNH NĂNG MỚI: Truyền hành động Click vào thẻ để mở Popup
                        onClickCard = { sinhVienXemChiTiet = sv },
                        onEdit = {
                            ten = sv.ten
                            mssv = sv.mssv
                            idDangSua = sv.id
                        },
                        onDelete = {
                            db.collection("SinhVien").document(sv.id).delete()
                        }
                    )
                }
            }
        }

        // TÍNH NĂNG MỚI: HIỂN THỊ POPUP CHI TIẾT
        // Nếu biến sinhVienXemChiTiet có dữ liệu (khác null) thì mới vẽ hộp thoại này ra
        sinhVienXemChiTiet?.let { sv ->
            AlertDialog(
                onDismissRequest = { sinhVienXemChiTiet = null }, // Tắt popup khi bấm ra ngoài
                icon = { Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("Hồ sơ Chi tiết") },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("Họ và Tên:", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                        Text(sv.ten.uppercase(), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)

                        Divider(modifier = Modifier.padding(vertical = 8.dp)) // Kẻ một đường ngang cho đẹp

                        Text("Mã số SV:", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                        Text(sv.mssv, style = MaterialTheme.typography.bodyLarge)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Hiển thị thêm mã ID của Firebase để bạn thấy dữ liệu thực tế
                        Text("ID Dữ liệu trên Firebase:", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                        Text(sv.id, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                },
                confirmButton = {
                    Button(onClick = { sinhVienXemChiTiet = null }) {
                        Text("Đóng")
                    }
                }
            )
        }
    }

    @Composable
    fun OutlinedTextFieldWithIcon(value: String, onValueChange: (String) -> Unit, label: String, icon: ImageVector) {
        OutlinedTextField(
            value = value, onValueChange = onValueChange, label = { Text(label) },
            leadingIcon = { Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
        )
    }

    @Composable
    fun SinhVienCardStyled(sv: SinhVien, onClickCard: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
        Card(
            // TÍNH NĂNG MỚI: Thêm Modifier.clickable để thẻ có thể bấm được
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .clickable { onClickCard() },
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFFE0E0E0))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = sv.ten.uppercase(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 4.dp))
                Text(text = "MSSV: ${sv.mssv}", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)

                Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onEdit, shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.textButtonColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f), contentColor = MaterialTheme.colorScheme.secondary)) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp).padding(end = 4.dp))
                        Text("Sửa")
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    TextButton(onClick = onDelete, shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.textButtonColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f), contentColor = MaterialTheme.colorScheme.error)) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp).padding(end = 4.dp))
                        Text("Xóa")
                    }
                }
            }
        }
    }
}