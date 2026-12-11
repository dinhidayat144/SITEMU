-- Dibantu ChatGPT: tambahkan riwayat klaim dan satu serah terima per barang.
-- Jalankan setelah sitemu_e5.sql dari Checkpoint 2. Tidak menghapus data lama.
use sitemu;

create table if not exists klaim_pengambilan (
    id_klaim bigint not null auto_increment,
    kode_barang varchar(20) not null,
    nama_pengaju varchar(80) not null,
    bukti varchar(300) not null,
    status enum('MENUNGGU','DISETUJUI') not null default 'MENUNGGU',
    waktu_klaim datetime not null default current_timestamp,
    primary key (id_klaim),
    unique key uq_klaim_barang (kode_barang, id_klaim),
    constraint fk_klaim_barang foreign key (kode_barang)
        references barang_temuan(kode) on delete restrict
) engine=InnoDB;

create table if not exists serah_terima (
    kode_barang varchar(20) not null,
    id_klaim bigint not null,
    nama_petugas varchar(80) not null,
    waktu_serah datetime not null default current_timestamp,
    primary key (kode_barang),
    constraint fk_serah_klaim foreign key (kode_barang, id_klaim)
        references klaim_pengambilan(kode_barang, id_klaim) on delete restrict
) engine=InnoDB;

show tables;
