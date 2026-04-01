import chisel3._
import chisel3.util._
import RiscvConstants._

class MEM_WB_Bundle extends Bundle {
  val alu_result = UInt(32.W)
  val mem_data   = UInt(32.W)
  val rd_addr    = UInt(5.W)
  val reg_write  = Bool()
  val mem_read   = Bool()
}

class MEM_Stage extends Module {
  val io = IO(new Bundle {
    val ex_mem_i = Input(new EX_MEM_Bundle)
    val mem_r_data = Input(UInt(32.W))
    val mem_addr = Output(UInt(32.W))
    val mem_w_data = Output(UInt(32.W))
    val mem_w_ena = Output(Bool())
    val mem_b_ena = Output(UInt(4.W))
    val mem_wb_o = Output(new MEM_WB_Bundle)
  })

  val bundle_i = io.ex_mem_i

  val mem_ctrl = Module(new MemAccessControl())
  mem_ctrl.io.mem_size  := bundle_i.mem_size
  mem_ctrl.io.addr      := bundle_i.alu_result
  mem_ctrl.io.read_data := io.mem_r_data

  io.mem_addr  := bundle_i.alu_result
  io.mem_w_ena  := bundle_i.mem_write
  io.mem_b_ena := mem_ctrl.io.b_ena

  val shift_amount = bundle_i.alu_result(1, 0) * 8.U
  io.mem_w_data := bundle_i.store_data << shift_amount

  io.mem_wb_o.alu_result := bundle_i.alu_result
  io.mem_wb_o.mem_data   := mem_ctrl.io.for_read_data
  io.mem_wb_o.rd_addr    := bundle_i.rd_addr
  io.mem_wb_o.reg_write  := bundle_i.reg_write
  io.mem_wb_o.mem_read   := bundle_i.mem_read
}
