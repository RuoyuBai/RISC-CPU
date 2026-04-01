import chisel3._
import chisel3.util._
import RiscvConstants._

class RiscvTop extends Module {
  val io = IO(new Bundle {})

  val imem = Module(new InstrMemory())
  val dmem = Module(new DataMemory())

  val if_stage  = Module(new IF_Stage())
  val id_stage  = Module(new ID_Stage())
  val ex_stage  = Module(new EX_Stage())
  val mem_stage = Module(new MEM_Stage())

  val if_id_reg  = Module(new IF_ID_Reg())
  val id_ex_reg  = Module(new ID_EX_Reg())
  val ex_mem_reg = Module(new EX_MEM_Reg())
  val mem_wb_reg = Module(new MEM_WB_Reg())

  val hazard     = Module(new Hazard())
  val forwarding = Module(new Forwarding())

  val wb_write_data = WireDefault(0.U(32.W))

  imem.io.addr          := if_stage.io.instr_addr
  if_stage.io.instr_i   := imem.io.data

  if_stage.io.jump_taken := ex_stage.io.jump_taken
  if_stage.io.jump_addr  := ex_stage.io.jump_addr

  if_stage.io.stall      := hazard.io.stall

  if_id_reg.io.in_bundle := if_stage.io.if_id_o
  if_id_reg.io.stall     := hazard.io.stall
  if_id_reg.io.flush     := ex_stage.io.jump_taken

  val if_id_out = if_id_reg.io.out_bundle
  id_stage.io.if_id_i := if_id_out

  val wb_bundle = mem_wb_reg.io.bundle_o
  id_stage.io.wb_reg_w_data := wb_write_data
  id_stage.io.wb_reg_w_addr := wb_bundle.rd_addr
  id_stage.io.wb_reg_w_ena  := wb_bundle.reg_write

  hazard.io.id_ex_mem_r := id_ex_reg.io.out_bundle.mem_read
  hazard.io.id_ex_rd    := id_ex_reg.io.out_bundle.rd_addr
  hazard.io.if_id_rs1   := if_id_out.instr(19, 15)
  hazard.io.if_id_rs2   := if_id_out.instr(24, 20)

  id_ex_reg.io.in_bundle := id_stage.io.id_ex_o
  id_ex_reg.io.stall_i   := hazard.io.stall
  id_ex_reg.io.flush_i   := ex_stage.io.jump_taken

  val id_ex_out = id_ex_reg.io.out_bundle
  ex_stage.io.id_ex_i := id_ex_out

  forwarding.io.id_ex_rs1    := id_ex_out.rs1_addr
  forwarding.io.id_ex_rs2    := id_ex_out.rs2_addr
  forwarding.io.ex_mem_rd    := ex_mem_reg.io.bundle_o.rd_addr
  forwarding.io.ex_mem_reg_w := ex_mem_reg.io.bundle_o.reg_write
  forwarding.io.mem_wb_rd    := wb_bundle.rd_addr
  forwarding.io.mem_wb_reg_w := wb_bundle.reg_write

  ex_stage.io.forward_a_sel := forwarding.io.forward_a_sel
  ex_stage.io.forward_b_sel := forwarding.io.forward_b_sel

  ex_stage.io.forward_mem_data := ex_mem_reg.io.bundle_o.alu_result
  ex_stage.io.forward_wb_data  := wb_write_data

  ex_mem_reg.io.bundle_i := ex_stage.io.ex_mem_o
  ex_mem_reg.io.flush     := false.B

  mem_stage.io.ex_mem_i    := ex_mem_reg.io.bundle_o

  dmem.io.addr     := mem_stage.io.mem_addr
  dmem.io.wdata    := mem_stage.io.mem_w_data
  dmem.io.w_ena    := mem_stage.io.mem_w_ena
  dmem.io.b_ena    := mem_stage.io.mem_b_ena
  mem_stage.io.mem_r_data := dmem.io.rdata

  mem_wb_reg.io.bundle_i := mem_stage.io.mem_wb_o
  mem_wb_reg.io.stall     := false.B
  mem_wb_reg.io.flush     := false.B

  wb_write_data := Mux(wb_bundle.mem_read, wb_bundle.mem_data, wb_bundle.alu_result)

}
