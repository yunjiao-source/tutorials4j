package tutorials4j.toolkit.core.model;

import java.util.Objects;

/**
 * 是/否枚举。
 *
 * <p>以枚举项表示布尔语义，并提供与整数、布尔值之间的相互转换方法。
 *
 * @author YunJiao Yang
 */
public enum YesNoEnum {
  /** 否 */
  no,
  /** 是 */
  yes;

  /**
   * 判断当前枚举项是否为“是”。
   *
   * @return 为“是”返回 true，否则返回 false
   */
  public boolean isTrue() {
    return Objects.equals(this, yes);
  }

  /**
   * 判断当前枚举项是否为“否”。
   *
   * @return 为“否”返回 true，否则返回 false
   */
  public boolean isFalse() {
    return Objects.equals(this, no);
  }

  /**
   * 转换为整数值，取枚举项的序号。
   *
   * @return 枚举序号
   */
  public int toInt() {
    return ordinal();
  }

  /**
   * 根据整数序号解析枚举项。
   *
   * @param ordinal 枚举序号，仅支持 0 和 1
   * @return 对应的枚举项
   * @throws IllegalArgumentException 当序号不是 0 或 1 时抛出
   */
  public static YesNoEnum formInt(int ordinal) {
    if (ordinal == 1) {
      return yes;
    } else if (ordinal == 0) {
      return no;
    }
    throw new IllegalArgumentException("Unknown YesNoEnum ordinal: " + ordinal);
  }

  /**
   * 判断指定枚举项是否为“是”。
   *
   * @param yesNoEnum 待判断的枚举项
   * @return 为“是”返回 true，否则返回 false
   */
  public static boolean isTrue(YesNoEnum yesNoEnum) {
    return Objects.equals(YesNoEnum.yes, yesNoEnum);
  }

  /**
   * 判断指定枚举项是否为“否”。
   *
   * @param yesNoEnum 待判断的枚举项
   * @return 为“否”返回 true，否则返回 false
   */
  public static boolean isFalse(YesNoEnum yesNoEnum) {
    return Objects.equals(YesNoEnum.no, yesNoEnum);
  }

  /**
   * 将布尔值转换为枚举项。
   *
   * @param b 布尔值
   * @return true 返回 yes，false 返回 no，null 返回 null
   */
  public static YesNoEnum valueOf(Boolean b) {
    if (b == null) {
      return null;
    }

    return b ? yes : no;
  }
}
