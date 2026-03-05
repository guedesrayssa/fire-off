import type { Resource } from "./types";

export const mockResources: Resource[] = [
{ id:"PLN-001", type:"PLANE", uf:"SP", baseName:"Campinas", status:"AVAILABLE" },
{ id:"PLN-002", type:"PLANE", uf:"SP", baseName:"Ribeirão Preto", status:"IN_USE" },
{ id:"PLN-003", type:"PLANE", uf:"MS", baseName:"Campo Grande", status:"AVAILABLE" },
{ id:"PLN-004", type:"PLANE", uf:"MT", baseName:"Cuiabá", status:"MAINTENANCE" },
{ id:"PLN-005", type:"PLANE", uf:"GO", baseName:"Goiânia", status:"IN_USE" },
{ id:"PLN-006", type:"PLANE", uf:"PA", baseName:"Belém", status:"AVAILABLE" },

{ id:"HEL-001", type:"HELICOPTER", uf:"SP", baseName:"São José dos Campos", status:"AVAILABLE" },
{ id:"HEL-002", type:"HELICOPTER", uf:"SP", baseName:"Campinas", status:"IN_USE" },
{ id:"HEL-003", type:"HELICOPTER", uf:"BA", baseName:"Salvador", status:"AVAILABLE" },
{ id:"HEL-004", type:"HELICOPTER", uf:"BA", baseName:"Ilhéus", status:"MAINTENANCE" },
{ id:"HEL-005", type:"HELICOPTER", uf:"MT", baseName:"Sinop", status:"IN_USE" },
{ id:"HEL-006", type:"HELICOPTER", uf:"PA", baseName:"Santarém", status:"AVAILABLE" },

{ id:"TRK-001", type:"TRUCK", uf:"SP", baseName:"Campinas", status:"AVAILABLE" },
{ id:"TRK-002", type:"TRUCK", uf:"SP", baseName:"Sorocaba", status:"IN_USE" },
{ id:"TRK-003", type:"TRUCK", uf:"SP", baseName:"Ribeirão Preto", status:"AVAILABLE" },
{ id:"TRK-004", type:"TRUCK", uf:"SP", baseName:"Bauru", status:"MAINTENANCE" },
{ id:"TRK-005", type:"TRUCK", uf:"MS", baseName:"Campo Grande", status:"IN_USE" },
{ id:"TRK-006", type:"TRUCK", uf:"MS", baseName:"Dourados", status:"AVAILABLE" },
{ id:"TRK-007", type:"TRUCK", uf:"MT", baseName:"Cuiabá", status:"AVAILABLE" },
{ id:"TRK-008", type:"TRUCK", uf:"MT", baseName:"Sinop", status:"IN_USE" },
{ id:"TRK-009", type:"TRUCK", uf:"MT", baseName:"Rondonópolis", status:"AVAILABLE" },
{ id:"TRK-010", type:"TRUCK", uf:"GO", baseName:"Goiânia", status:"MAINTENANCE" },
{ id:"TRK-011", type:"TRUCK", uf:"GO", baseName:"Rio Verde", status:"AVAILABLE" },
{ id:"TRK-012", type:"TRUCK", uf:"GO", baseName:"Anápolis", status:"IN_USE" },
{ id:"TRK-013", type:"TRUCK", uf:"BA", baseName:"Salvador", status:"AVAILABLE" },
{ id:"TRK-014", type:"TRUCK", uf:"BA", baseName:"Feira de Santana", status:"AVAILABLE" },
{ id:"TRK-015", type:"TRUCK", uf:"BA", baseName:"Barreiras", status:"IN_USE" },
{ id:"TRK-016", type:"TRUCK", uf:"PA", baseName:"Belém", status:"AVAILABLE" },
{ id:"TRK-017", type:"TRUCK", uf:"PA", baseName:"Marabá", status:"IN_USE" },
{ id:"TRK-018", type:"TRUCK", uf:"PA", baseName:"Parauapebas", status:"MAINTENANCE" },
{ id:"TRK-019", type:"TRUCK", uf:"MA", baseName:"Imperatriz", status:"AVAILABLE" },
{ id:"TRK-020", type:"TRUCK", uf:"MA", baseName:"São Luís", status:"IN_USE" }
];
