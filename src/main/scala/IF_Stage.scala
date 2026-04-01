import chisel3._
import chisel3.util._
import RiscvConstants._

class IF_ID_Bundle extends Bundle{
  val pc = UInt(32.W)
  val instr = UInt(32.W)
}

class IF_Stage extends Module {
  val io = IO(new Bundle {
    val instr_i = Input(UInt(32.W))
    val jump_taken = Input(Bool())
    val jump_addr = Input(UInt(32.W))
    val stall = Input(Bool())
    val instr_addr = Output(UInt(32.W))
    val if_id_o = Output(new IF_ID_Bundle)
  })

  val pc_current = RegInit(0.U(32.W))
  val pc_next    = WireDefault(0.U(32.W))
  pc_current := pc_next

  when(io.jump_taken){
    pc_next := io.jump_addr
  } .elsewhen(io.stall){
    pc_next := pc_current
  } .otherwise{
    pc_next := pc_current + 4.U
  }

  val NOP = "h00000013".U(32.W)
  io.if_id_o.instr := Mux(io.jump_taken, NOP, io.instr_i)
  io.if_id_o.pc := pc_current

  io.instr_addr := pc_current
}
