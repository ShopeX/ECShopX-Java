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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取自提地址配置成功信封，对应
 * {@code ApiResult.ok(SelfdeliveryAddressRedisService.readWholeList(companyId))}：data 为地址行数组。
 * Redis selfDeliveryAddress:{companyId} 缺失/空白/解析失败 → []；存储为单 Map 时回退 [map]。
 * 行为 Map 透传（保存侧原样写入）；5 个固定键由保存侧 validateSelfdeliveryRows 证实必填，其余键运行时透传。
 */
@Schema(name = "CompanysSelfdeliveryAddressGetSuccessEnvelope")
public class CompanysSelfdeliveryAddressGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "自提地址行数组（未配置/解析失败 []；行 5 固定键 + 透传键）")
	public List<CompanysSelfdeliveryAddressGetRowDoc> data;

	@Schema(
			name = "CompanysSelfdeliveryAddressGetRow",
			description = "自提地址行（Map 透传：5 固定键由保存侧校验证实，其余保存时传入的键原样返回）")
	public static class CompanysSelfdeliveryAddressGetRowDoc {

		@Schema(description = "收货人姓名（保存侧必填「收货人姓名不能为空」；值原样透传）", example = "张三")
		public Object username;

		@Schema(description = "手机号（保存侧必填「手机号不能为空」；值原样透传）", example = "13800138000")
		public Object telephone;

		@Schema(description = "地区 ID（保存侧必填「地区不能为空」；值原样透传）", example = "310100")
		public Object regions_id;

		@Schema(description = "详细地址（保存侧必填「详细地址不能为空」；值原样透传）", example = "某某路 100 号")
		public Object adrdetail;

		@Schema(description = "地区（保存侧必填「地区不能为空」；值原样透传，形态由保存侧决定）",
				example = "[\"上海市\",\"上海市\",\"黄浦区\"]")
		public Object regions;
	}
}