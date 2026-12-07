/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；推广员信息成功信封（popularize front PromoterController.getPromoterInfo →
 * PromoterFrontGetPromoterInfoService.getPromoterInfo）。
 *
 * <p>证据：**data 两形态**——
 * <ul>
 *   <li>目标 user_id ≤0 或该会员无推广员行 → {@code Collections.emptyList()}，即 **data = []**</li>
 *   <li>否则为宽行对象，且按 user_id 参数分两条组装路径：
 *     <ol>
 *       <li>**查本人**（user_id 缺省/空串/字面 "0"）：完整宽行（会员宽切片 35 键 ∪ 推广员 23 键 ∪ 富化 9 键）
 *           + selfInfo=null + 配置/标志键；nickname/mobile 先被 JWT claims 覆盖再脱敏</li>
 *       <li>**查他人**（user_id 为其他非空且非 "0" 的值）：**仅 11 键白名单**
 *           + selfInfo/parentInfo 嵌套（本人有推广员行时）+ 同样的配置/标志键</li>
 *     </ol>
 *   </li>
 * </ul>
 * 本 schema 用 {@code oneOf} 表达「空数组 / 宽行对象」，宽行对象内以字段描述标注「仅本人路径」的键。
 *
 * <p>脱敏：顶层 mobile/pmobile → maskMobile，username/nickname → maskTruename（空值统一置 ""）；
 * parent_info 内 pmobile/mobile/region_mobile/username/nickname 同规则（**顶层 region_mobile 不脱敏**）。
 *
 * <p>副作用：无（只读 SELECT + Redis 配置读取）。
 */
@Schema(
		name = "PopularizeFrontPromoterInfoSuccessEnvelope",
		description = "推广员信息成功信封（data 为 [] 或宽行对象；查他人时仅 11 键白名单 + 嵌套/配置键）")
public class PopularizeFrontPromoterInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description =
					"结果两形态：① 目标 user_id ≤0 或无推广员行 → **空数组 []**；"
							+ "② 宽行对象（查本人为完整宽行；查他人仅 11 键白名单 + selfInfo/parentInfo + 配置标志键）。"
							+ "完整样例见本操作 200 响应的 examples")
	@ArraySchema(
			arraySchema = @Schema(description = "data 为数组时恒空"),
			schema = @Schema(implementation = PopularizeFrontPromoterInfoDataDoc.class))
	public List<Object> data;

	/**
	 * 宽行键集合。证据：{@code MemberAccountService.readMemberWideMergeSlice}（35 键）
	 * ∪ {@code PromoterFrontPromoterInfoReadService.promoterEntityToSnakeRow}（23 键）
	 * ∪ {@code enrichPromoterRow}（children_count/bind_date/mobile/username/nickname/headimgurl/
	 * promoter_grade_name/is_open_promoter_grade/parent_info，另 OEM identity_name）
	 * ∪ {@code PromoterFrontGetPromoterInfoService} 追加的配置与标志键。
	 */
	@Schema(name = "PopularizeFrontPromoterInfoData", description = "推广员信息宽行")
	public static class PopularizeFrontPromoterInfoDataDoc {

		// ── 会员宽切片（readMemberWideMergeSlice；查他人路径不含这些键，除 user_id/username/mobile） ──

		@Schema(description = "会员 ID（**字符串**；两条路径都有）", example = "102")
		public String user_id;

		@Schema(description = "公司 ID（**字符串**；仅本人路径）", example = "38")
		public String company_id;

		@Schema(description = "会员等级 ID（**字符串**，null → \"0\"；仅本人路径）", example = "1")
		public String grade_id;

		@Schema(description = "区域手机号（**顶层不脱敏**；无 → 空串；仅本人路径）", example = "86-13800000000")
		public String region_mobile;

		@Schema(description = "手机国家码（无 → 空串；仅本人路径）", example = "86")
		public String mobile_country_code;

		@Schema(description = "会员密码列原样透传（**代码现状：本端未剔除该键**；仅本人路径）", example = "")
		public String password;

		@Schema(description = "会员卡号（无 → 空串；仅本人路径）", example = "")
		public String user_card_code;

		@Schema(description = "线下卡号（可 null；仅本人路径）", example = "")
		public String offline_card_code;

		@Schema(description = "授权方 appid（可 null；仅本人路径）", example = "wx1234567890abcdef")
		public String authorizer_appid;

		@Schema(description = "小程序 appid（无 → 空串；仅本人路径）", example = "wx1234567890abcdef")
		public String wxa_appid;

		@Schema(description = "推荐人 ID（**字符串**，null → \"0\"；仅本人路径）", example = "0")
		public String inviter_id;

		@Schema(description = "来源渠道（无 → 空串；仅本人路径）", example = "")
		public String source_from;

		@Schema(description = "来源 ID（**字符串**；仅本人路径）", example = "0")
		public String source_id;

		@Schema(description = "归属导购 ID（**字符串**；仅本人路径）", example = "0")
		public String monitor_id;

		@Schema(description = "最近来源 ID（**字符串**；仅本人路径）", example = "0")
		public String latest_source_id;

		@Schema(description = "最近归属导购 ID（**字符串**；仅本人路径）", example = "0")
		public String latest_monitor_id;

		@Schema(description = "会员备注（无 → 空串；仅本人路径）", example = "")
		public String remarks;

		@Schema(description = "会员创建年（**字符串**，null → \"0\"；仅本人路径）", example = "2026")
		public String created_year;

		@Schema(description = "会员创建月（**字符串**；仅本人路径）", example = "12")
		public String created_month;

		@Schema(description = "会员创建日（**字符串**；仅本人路径）", example = "7")
		public String created_day;

		@Schema(description = "会员更新时间（**字符串**；可 null；仅本人路径）", example = "1765123200")
		public String updated;

		@Schema(description = "是否可使用积分（**字符串** \"1\"/\"0\"；仅本人路径）", example = "0")
		public String use_point;

		@Schema(description = "第三方数据（third_data JSON 宽松解析；空/解析失败 → null；仅本人路径）", example = "{}")
		public Object third_data;

		@Schema(description = "支付宝 appid（无 → 空串；仅本人路径）", example = "")
		public String alipay_appid;

		@Schema(description = "发票导购（可 null；仅本人路径）", example = "")
		public String fp_salesperson;

		@Schema(description = "是否有发票信息（**字符串** \"1\"/\"0\"；仅本人路径）", example = "0")
		public String has_fp;

		@Schema(description = "注册门店 ID（**字符串**；仅本人路径）", example = "0")
		public String reg_distributor;

		@Schema(description = "注册导购（无 → 空串；仅本人路径）", example = "")
		public String reg_salesperson;

		@Schema(description = "是否已成为好友（**字符串** \"1\"/\"0\"；仅本人路径）", example = "0")
		public String is_become_friend;

		@Schema(description = "运营门店 ID（**字符串**；仅本人路径）", example = "0")
		public String op_distributor;

		@Schema(description = "性别（**字符串**，null → \"0\"；仅本人路径）", example = "0")
		public String sex;

		@Schema(description = "会员注册日期（yyyy-MM-dd HH:mm:ss，Asia/Shanghai；created≤0 → 空串；仅本人路径）", example = "2026-12-07 20:00:00")
		public String created_date;

		// ── 推广员行（promoterEntityToSnakeRow） ──

		@Schema(description = "推广员主键（**字符串化**；仅本人路径）", example = "2")
		public String id;

		@Schema(description = "推广员主键（同 id 的字符串形态；仅本人路径）", example = "2")
		public String promoter_id;

		@Schema(description = "推广员身份 ID（**字符串化**；仅本人路径）", example = "0")
		public String identity_id;

		@Schema(description = "是否可发展下级（0/1；仅本人路径）", example = "0")
		public Integer is_subordinates;

		@Schema(description = "上级推广员主键（null/0 → 0；仅本人路径）", example = "0")
		public Long pid;

		@Schema(description = "上级手机号（null → 空串；**脱敏 maskMobile**；仅本人路径）", example = "138******0000")
		public String pmobile;

		@Schema(description = "上级推广员名称（空串 → null；仅本人路径）", example = "")
		public String pname;

		@Schema(description = "自定义店铺名称（空串 → null；两条路径都有）", example = "张三的小店")
		public String shop_name;

		@Schema(description = "提现支付宝姓名（null → 空串；仅本人路径）", example = "张三")
		public String alipay_name;

		@Schema(description = "店铺描述（空串 → null；两条路径都有）", example = "好物精选")
		public String brief;

		@Schema(description = "店铺封面（空串 → null；两条路径都有）", example = "https://cdn.example.com/shop.jpg")
		public String shop_pic;

		@Schema(description = "提现支付宝账号（空串 → null；仅本人路径）", example = "zhangsan@example.com")
		public String alipay_account;

		@Schema(description = "推广员等级（两条路径都有）", example = "1")
		public Integer grade_level;

		@Schema(description = "是否为推广员（0/1；两条路径都有）", example = "1")
		public Integer is_promoter;

		@Schema(description = "开店状态 0 未开店 1 已开店 2 申请中 3 禁用 4 审核拒绝（仅本人路径）", example = "1")
		public Integer shop_status;

		@Schema(description = "审核拒绝原因（空串 → null；仅本人路径）", example = "")
		public String reason;

		@Schema(description = "是否禁用（0/1；两条路径都有）", example = "0")
		public Integer disabled;

		@Schema(description = "是否有购买记录（0/1；仅本人路径）", example = "1")
		public Integer is_buy;

		@Schema(description = "推广员名称（空串 → null；仅本人路径）", example = "")
		public String promoter_name;

		@Schema(description = "地区 ID（空串 → null；仅本人路径）", example = "")
		public String regions_id;

		@Schema(description = "地址（空串 → null；仅本人路径）", example = "")
		public String address;

		@Schema(description = "推广员绑定时间（Unix 秒；仅本人路径）", example = "1765123200")
		public Integer created;

		// ── 富化键（enrichPromoterRow） ──

		@Schema(description = "手机号（会员摘要；查本人时先被 claims.mobile 覆盖；**脱敏 maskMobile**，空 → \"\"；两条路径都有）", example = "138******0000")
		public String mobile;

		@Schema(description = "用户名（会员摘要；**脱敏 maskTruename**，空 → \"\"；两条路径都有）", example = "*三")
		public String username;

		@Schema(description = "微信头像（无资料 → null；查他人路径 null → \"\"；**不脱敏**；两条路径都有）", example = "https://cdn.example.com/h.jpg")
		public String headimgurl;

		@Schema(description = "微信昵称（**脱敏 maskTruename**，空 → \"\"；两条路径都有）", example = "**昵称")
		public String nickname;

		@Schema(description = "直下级数量（countDirectChildrenByPidList；仅本人路径）", example = "3")
		public Long children_count;

		@Schema(description = "绑定日期（yyyy-MM-dd，Asia/Shanghai；created null → 空串；仅本人路径）", example = "2026-12-07")
		public String bind_date;

		@Schema(description = "等级显示名（仅本人路径）", example = "初级推广员")
		public String promoter_grade_name;

		@Schema(description = "等级功能开关（**字符串** \"true\"/\"false\"；仅本人路径）", example = "true")
		public String is_open_promoter_grade;

		@Schema(description = "身份名称（**条件键**：数云 OEM 且 identity_id>0 且命中；仅本人路径）", example = "团长")
		public String identity_name;

		@Schema(description = "上级推广员宽行（**恒存在**：无上级时为空壳 4 键 mobile/region_mobile/username/nickname，均 \"\"；仅本人路径）")
		public PopularizeFrontPromoterInfoParentDoc parent_info;

		// ── 控制器/服务追加的配置与标志键（两条路径都有） ──

		@Schema(description = "本人摘要嵌套：**查本人路径恒 null**；查他人且本人有推广员行时为 {user_id(字符串),is_valid}", example = "")
		public PopularizeFrontPromoterInfoSelfNestedDoc selfInfo;

		@Schema(description = "上级摘要嵌套（**条件键**：仅查他人且本人有推广员行且本人有上级时出现）")
		public PopularizeFrontPromoterInfoParentNestedDoc parentInfo;

		@Schema(description = "开店功能开关（布尔；配置 isOpenShop 字面 \"true\" 才为 true）", example = "true")
		public Boolean isOpenShop;

		@Schema(description = "分销功能开关（布尔；配置 isOpenPopularize 字面 \"true\" 才为 true）", example = "true")
		public Boolean isOpenPopularize;

		@Schema(description = "总部 logo（**条件键**：微信门店设置非空时才出现；值可 null）", example = "https://cdn.example.com/logo.png")
		public String headquarters_logo;

		@Schema(description = "推广员资料开关（布尔；**条件键**：配置含 isOpenPromoterInformation 时出现）", example = "false")
		public Boolean isOpenPromoterInformation;

		@Schema(description = "店铺图（**条件键**：配置含 shop_img 时出现，String.valueOf）", example = "")
		public String shop_img;

		@Schema(description = "店招图（**条件键**：配置含 banner_img 时出现）", example = "")
		public String banner_img;

		@Schema(description = "分享标题（**条件键**：配置含 share_title 时出现）", example = "")
		public String share_title;

		@Schema(description = "分享描述（**条件键**：配置含 share_des 时出现）", example = "")
		public String share_des;

		@Schema(description = "小程序分享图（**条件键**：配置含 applets_share_img 时出现）", example = "")
		public String applets_share_img;

		@Schema(description = "H5 分享图（**条件键**：配置含 h5_share_img 时出现）", example = "")
		public String h5_share_img;

		@Schema(description = "二维码背景图（配置 qrcode_bg_img；null → 空串）", example = "")
		public String qrcode_bg_img;

		@Schema(
				description =
						"顶层有效性（布尔）：isOpenShop 字面 \"false\"、isOpenPopularize 字面 **\"fasle\"（源码拼写）**、"
								+ "is_promoter≠1、disabled≠0、shop_status≠1 任一成立即 false",
				example = "true")
		public Boolean is_valid;

		@Schema(description = "推广员类型文案（**服务写死**「商家业务员」）", example = "商家业务员")
		public String type_promoter;

		@Schema(description = "推广员码背景图（**条件键**：仅数云 OEM；null → 空串）", example = "")
		public String promoter_qrcode_bg_img;

		@Schema(description = "是否展示推广员码（**条件键**：仅数云 OEM；默认 false，满足内部身份条件时 true）", example = "false")
		public Boolean is_show_promoter_qrcode;

		@Schema(description = "下级推广员数（**条件键**：仅数云 OEM 且展示推广员码时出现；1 层 BFS 计数）", example = "0")
		public Long child_promoter_num;

		@Schema(description = "是否展示下级推广员（**条件键**：仅数云 OEM；child_promoter_num>0 才 true）", example = "false")
		public Boolean show_child_promoter;
	}

	/** parent_info：上级推广员宽行（同 promoterEntityToSnakeRow + enrichPromoterRow，不含会员宽切片）。 */
	@Schema(name = "PopularizeFrontPromoterInfoParent", description = "上级推广员信息（无上级时为空壳 4 键）")
	public static class PopularizeFrontPromoterInfoParentDoc {

		@Schema(description = "上级推广员主键（Long；空壳时无此键）", example = "1")
		public Long id;

		@Schema(description = "上级公司 ID（Long）", example = "38")
		public Long company_id;

		@Schema(description = "上级会员 ID（Long）", example = "101")
		public Long user_id;

		@Schema(description = "上级身份 ID（Long）", example = "0")
		public Long identity_id;

		@Schema(description = "是否可发展下级", example = "0")
		public Integer is_subordinates;

		@Schema(description = "上级的上级推广员主键", example = "0")
		public Long pid;

		@Schema(description = "上级手机号（**脱敏 maskMobile**）", example = "138******0000")
		public String pmobile;

		@Schema(description = "上级推广员名称（空串 → null）", example = "")
		public String pname;

		@Schema(description = "上级店铺名（空串 → null）", example = "")
		public String shop_name;

		@Schema(description = "上级支付宝姓名", example = "")
		public String alipay_name;

		@Schema(description = "上级店铺描述（空串 → null）", example = "")
		public String brief;

		@Schema(description = "上级店铺封面（空串 → null）", example = "")
		public String shop_pic;

		@Schema(description = "上级支付宝账号（空串 → null）", example = "")
		public String alipay_account;

		@Schema(description = "上级等级", example = "1")
		public Integer grade_level;

		@Schema(description = "是否为推广员", example = "1")
		public Integer is_promoter;

		@Schema(description = "上级开店状态", example = "1")
		public Integer shop_status;

		@Schema(description = "审核拒绝原因（空串 → null）", example = "")
		public String reason;

		@Schema(description = "是否禁用", example = "0")
		public Integer disabled;

		@Schema(description = "是否有购买记录", example = "0")
		public Integer is_buy;

		@Schema(description = "推广员名称（空串 → null）", example = "")
		public String promoter_name;

		@Schema(description = "地区 ID（空串 → null）", example = "")
		public String regions_id;

		@Schema(description = "地址（空串 → null）", example = "")
		public String address;

		@Schema(description = "绑定时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "上级的直下级数量", example = "1")
		public Long children_count;

		@Schema(description = "绑定日期（yyyy-MM-dd，Asia/Shanghai）", example = "2026-12-07")
		public String bind_date;

		@Schema(description = "上级手机号（会员摘要；**脱敏 maskMobile**；空壳恒 \"\"）", example = "138******0000")
		public String mobile;

		@Schema(description = "上级用户名（**脱敏 maskTruename**；空壳恒 \"\"）", example = "*四")
		public String username;

		@Schema(description = "上级微信昵称（**脱敏 maskTruename**；空壳恒 \"\"）", example = "**昵称")
		public String nickname;

		@Schema(description = "上级微信头像（无 → null；不脱敏）", example = "https://cdn.example.com/p.jpg")
		public String headimgurl;

		@Schema(description = "上级等级显示名", example = "初级推广员")
		public String promoter_grade_name;

		@Schema(description = "等级功能开关（字符串）", example = "true")
		public String is_open_promoter_grade;

		@Schema(description = "区域手机号（**条件键**：空壳时存在；**脱敏 maskMobile**）", example = "")
		public String region_mobile;

		@Schema(description = "身份名称（**条件键**：数云 OEM 且命中）", example = "团长")
		public String identity_name;
	}

	/** selfInfo 嵌套（查他人路径）。 */
	@Schema(name = "PopularizeFrontPromoterInfoSelfNested", description = "本人摘要（查他人路径）")
	public static class PopularizeFrontPromoterInfoSelfNestedDoc {

		@Schema(description = "本人会员 ID（**字符串**；可 null）", example = "102")
		public String user_id;

		@Schema(description = "本人视角有效性（布尔；目标 is_promoter/disabled + 本人 shop_status + 配置开关）", example = "true")
		public Boolean is_valid;
	}

	/** parentInfo 嵌套（查他人路径）。 */
	@Schema(name = "PopularizeFrontPromoterInfoParentNested", description = "本人的上级摘要（查他人路径）")
	public static class PopularizeFrontPromoterInfoParentNestedDoc {

		@Schema(description = "上级会员 ID（**Long**，来自 parent_info.user_id）", example = "101")
		public Long user_id;

		@Schema(description = "上级视角有效性（布尔；目标 is_promoter/disabled + 上级 shop_status + 配置开关）", example = "true")
		public Boolean is_valid;
	}
}