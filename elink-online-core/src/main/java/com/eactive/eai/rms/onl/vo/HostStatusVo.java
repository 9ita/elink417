package com.eactive.eai.rms.onl.vo;

/**
 * The Class HostStatusVo.
 * <ul>
 * <li>1. Function :HOST의 정보를 구성 하는 VO 모든 값은 Percentage입니다. </li>
 * <li>2. Summary :</li>
 * <li>3. Notification :</li>
 * </ul>
 * 
 * @author  : $Author: 박기섭 $
 * @version : $Revision: 1.1 $
 */
public class HostStatusVo extends MonitorDataVo {

    /** The Constant serialVersionUID. */
    private static final long serialVersionUID = -4047295946876814487L;

    /** The cpu. */
    private int cpu;

    /** The memory. */
    private int memory;

    /** The disk. */
    private int disk;

    /**
     * Gets the cpu.
     * 
     * @return the cpu
     */
    public int getCpu() {
        return cpu;
    }

    /**
     * Sets the cpu.
     * 
     * @param cpu the new cpu
     */
    public void setCpu(int cpu) {
        this.cpu = cpu;
    }

    /**
     * Gets the memory.
     * 
     * @return the memory
     */
    public int getMemory() {
        return memory;
    }

    /**
     * Sets the memory.
     * 
     * @param memory the new memory
     */
    public void setMemory(int memory) {
        this.memory = memory;
    }

    /**
     * Gets the disk.
     * 
     * @return the disk
     */
    public int getDisk() {
        return disk;
    }

    /**
     * Sets the disk.
     * 
     * @param disk the new disk
     */
    public void setDisk(int disk) {
        this.disk = disk;
    }

	@Override
	public String toString() {
		return "HostStatusVo [cpu=" + cpu + ", memory=" + memory + ", disk=" + disk + "]";
	}

}
