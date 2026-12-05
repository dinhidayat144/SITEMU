-- Dibantu ChatGPT: siapkan rak dan tabel barang untuk Checkpoint 2.
create database if not exists sitemu character set utf8mb4;
use sitemu;

create table if not exists lokasi_simpan (
    kode_rak varchar(12) primary key,
    label_rak varchar(60) not null
) engine=InnoDB;

create table if not exists barang_temuan (
    kode varchar(20) primary key,
    nama varchar(100) not null,
    tipe enum('UMUM','IDENTITAS') not null,
    kategori varchar(60) not null,
    lokasi_penemuan varchar(120) not null,
    tanggal_terima date not null,
    kode_rak varchar(12) not null,
    status enum('DITITIPKAN','DIKEMBALIKAN') not null default 'DITITIPKAN',
    foreign key (kode_rak) references lokasi_simpan(kode_rak)
) engine=InnoDB;

insert ignore into lokasi_simpan (kode_rak, label_rak) values ('A2', 'Rak A2'), ('B1', 'Rak B1');
