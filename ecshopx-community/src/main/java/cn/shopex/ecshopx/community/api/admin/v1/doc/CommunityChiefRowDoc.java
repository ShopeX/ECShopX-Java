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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；团长详情/列表行 DTO（{@code CommunityChiefListRowDto}，
 * SnakeCase + JsonInclude.ALWAYS：**27 键恒在，null 保留**）。
 * 详情 data=本对象或查无空数组 []（oneOf 数组形态见控制器注解示例）。
 */
@Schema(name = "CommunityChiefRow", description = "团长行（27 键，snake_case，null 键保留）")
public class CommunityChiefRowDoc {

	@Schema(description = "团长 id", nullable = true, example = "5")
	public Long chief_id;

	@Schema(description = "公司 id", nullable = true, example = "1")
	public Long company_id;

	@Schema(description = "团长名称", nullable = true, example = "张三")
	public String chief_name;

	@Schema(description = "团长头像 URL", nullable = true)
	public String chief_avatar;

	@Schema(description = "团长手机号（本接口明文输出，无 DataPass 遮罩）", nullable = true, example = "13800138000")
	public String chief_mobile;

	@Schema(description = "团长简介", nullable = true)
	public String chief_desc;

	@Schema(description = "团长详细介绍", nullable = true)
	public String chief_intro;

	@Schema(description = "省", nullable = true, example = "上海市")
	public String province;

	@Schema(description = "市", nullable = true, example = "上海市")
	public String city;

	@Schema(description = "区", nullable = true, example = "黄浦区")
	public String area;

	@Schema(description = "地区编号集合（库内 JSON 字符串原样）", nullable = true, example = "[\"310000\",\"310100\",\"310101\"]")
	public String regions_id;

	@Schema(description = "地区名称集合（库内 JSON 字符串原样）", nullable = true, example = "[\"上海市\",\"上海市\",\"黄浦区\"]")
	public String regions;

	@Schema(description = "具体地址（最长 500）", nullable = true, example = "示例路100号")
	public String address;

	@Schema(description = "地图纬度（源注释如此；字符串）", nullable = true)
	public String lng;

	@Schema(description = "地图经度（源注释如此；字符串）", nullable = true)
	public String lat;

	@Schema(description = "会员 id（缺省 0）", nullable = true, example = "5")
	public Long user_id;

	@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
	public Long created_at;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Long updated_at;

	@Schema(description = "提现支付宝姓名", nullable = true, example = "张三")
	public String alipay_name;

	@Schema(description = "提现支付宝账号", nullable = true)
	public String alipay_account;

	@Schema(description = "银行名称", nullable = true)
	public String bank_name;

	@Schema(description = "提现银行卡号", nullable = true)
	public String bankcard_no;

	@Schema(description = "申请时间（团长申请单 created_at；无申请记录 null）", nullable = true, example = "1700000000")
	public Long apply_time;

	@Schema(description = "审批时间（店铺绑定 bound_time；未绑定 null）", nullable = true, example = "1700000000")
	public Long approve_time;

	@Schema(description = "店铺 id（绑定行 distributor_id；0 平台）", nullable = true, example = "12")
	public Long distributor_id;

	@Schema(description = "来源派生：有团长申请记录=1，无=0（SQL CASE）", nullable = true, example = "1")
	public Integer source;

	@Schema(description = "申请附加数据（团长申请单 extra_data 原样；无申请 null）", nullable = true)
	public String extra_data;
}