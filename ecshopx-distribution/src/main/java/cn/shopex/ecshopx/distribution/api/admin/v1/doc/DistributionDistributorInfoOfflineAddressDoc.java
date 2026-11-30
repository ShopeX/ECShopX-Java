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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺详情 offline_aftersales_address 对象形态（DistributorAftersalesAddressReadService.readOfflineAftersalesAddress:406-429）。
 * 恒 22 键（return_type=offline 的首条地址；无则上层置 []）。contact/mobile 此处原样返回。类型证据：DistributorAftersalesAddress 域。
 */
@Schema(name = "DistributionDistributorInfoOfflineAddress", description = "线下售后地址（恒 22 键）")
public class DistributionDistributorInfoOfflineAddressDoc {

	@Schema(description = "售后地址 ID", example = "1")
	public Long address_id;

	@Schema(description = "店铺 ID", example = "1")
	public Long distributor_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "省", example = "广东")
	public String province;

	@Schema(description = "市", example = "深圳")
	public String city;

	@Schema(description = "区/县", example = "南山区")
	public String area;

	@Schema(description = "地区 ID（原样存储文本/JSON）", example = "[1,2,3]")
	public String regions_id;

	@Schema(description = "地区名（原样存储文本/JSON）", example = "[\"广东\",\"深圳\",\"南山区\"]")
	public String regions;

	@Schema(description = "详细地址", example = "示例路 1 号")
	public String address;

	@Schema(description = "纬度（字符串，可空）", nullable = true)
	public String lng;

	@Schema(description = "经度（字符串，可空）", nullable = true)
	public String lat;

	@Schema(description = "联系人", example = "张三")
	public String contact;

	@Schema(description = "联系人手机号", example = "13800000000")
	public String mobile;

	@Schema(description = "邮政编码（可空）", nullable = true)
	public Integer post_code;

	@Schema(description = "默认地址（1 是 / 2 否）", example = "2")
	public Integer is_default;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Long updated;

	@Schema(description = "商户 ID", example = "0")
	public Long merchant_id;

	@Schema(description = "退货点名称", example = "示例退货点")
	public String name;

	@Schema(description = "营业时间（可空）", nullable = true)
	public String hours;

	@Schema(description = "退货方式（offline 到店退）", example = "offline")
	public String return_type;

	@Schema(description = "供应商 ID", example = "0")
	public Integer supplier_id;
}