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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;


/**
 * 仅 OpenAPI 文档；敏感数据申请详情成功信封，对应
 * {@code ApiResult.ok(OperatorDataPassDetailPortImpl.fetchDataPassDetail(passId, callerType))}：
 * data=申请 16 固定键 + ExPass 5 派生键 + operator_info（申请者账号 27 键或查无 []）。
 * 证据：{@code OperatorDataPassDetailPortImpl}（ecshopx-distribution）、{@code OperatorsMapper.selectInfo}、
 * {@code DistributorRowMaps.toApiRow} + {@code DistributorListRowFormatService}、
 * {@code DistributorSelfMetaService.getDistributorSelfSimpleInfo}、{@code OperatorDeliveryStaffRoleDataService.roleToRow}。
 */
@Schema(name = "CompanysDataPassDetailSuccessEnvelope")
public class CompanysDataPassDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "申请详情（21 键 + operator_info）")
	public CompanysDataPassDetailDataDoc data;

	@Schema(name = "CompanysDataPassDetailData")
	public static class CompanysDataPassDetailDataDoc {

		@Schema(description = "审核 id（null 归 0）", nullable = true, example = "10")
		public Long pass_id;

		@Schema(description = "公司 id（null 归 0）", nullable = true, example = "1")
		public Long company_id;

		@Schema(description = "申请者操作员 id", nullable = true, example = "3")
		public Integer operator_id;

		@Schema(description = "审批状态：0 未审批 / 1 同意 / 2 驳回", nullable = true, example = "1")
		public Integer status;

		@Schema(description = "关闭状态：0 未关闭 / 1 关闭", nullable = true, example = "0")
		public Integer is_closed;

		@Schema(description = "申请理由（null 归空串）", nullable = true, example = "客服需要联系会员")
		public String reason;

		@Schema(description = "审批备注（null 归空串）", nullable = true, example = "同意，限本周")
		public String remarks;

		@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer create_time;

		@Schema(description = "审批时间（Unix 秒；未审批 0）", nullable = true, example = "1700003600")
		public Integer approve_time;

		@Schema(description = "商户 id（null 归 0；0=总部）", nullable = true, example = "0")
		public Long merchant_id;

		@Schema(description = "生效规则原串（如 8:00-18:00 1-5；null 归空串）", nullable = true, example = "8:00-18:00 1-5")
		public String rule;

		@Schema(description = "时间段（rule 首段；* 归空串=全天）", nullable = true, example = "8:00-18:00")
		public String range;

		@Schema(description = "日期类型（0 每天 / 1 每周一到周五）", nullable = true, example = "1")
		public Integer date_type;

		@Schema(description = "生效开始日期（yyyy-MM-dd 系统时区）", nullable = true, example = "2023-11-15")
		public String start_time;

		@Schema(description = "生效结束日期（yyyy-MM-dd）", nullable = true, example = "2023-11-22")
		public String end_time;

		@Schema(description = "权限说明文案（拼接）", nullable = true, example = "每周一到周五 8:00 到 18:00 有权限，生效时间：2023-11-15，结束时间：2023-11-22")
		public String ex;

		@Schema(description = "申请者账号信息（27 键；**账号查无时整个键为 []**；password 已剔除）")
		public CompanysDataPassOperatorInfoDoc operator_info;
	}


	/** 证据：{@code OperatorsMapper.operatorColumns}（25 列，剔 password=24）+ enrich 3 键（distributors/work_userid/role_data）。 */
	@Schema(name = "CompanysDataPassOperatorInfo", description = "申请者账号信息（27 键）")
	public static class CompanysDataPassOperatorInfoDoc {

		@Schema(description = "* Copyright 2019-2026 ShopeX  *  * Licensed under the Apache License, Version 2.0 (the \"License\");  * you may not use this file except in compliance with the License.  * You may obtain a copy of the License at  *  *     http://www.apache.org/licenses/LICENSE-2.0  *  * Unless required by applicable law or agreed to in writing, software  * distributed under the License is distributed on an \"AS IS\" BASIS,  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.  * See the License for the specific language governing permissions and  * limitations under the License.  */  package cn.shopex.ecshopx.companys.domain;  import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex; import cn.shopex.ecshopx.common.mybatis.metadata.MpId; import cn.shopex.ecshopx.common.mybatis.metadata.MpField; import cn.shopex.ecshopx.common.mybatis.metadata.MpTable; import com.baomidou.mybatisplus.annotation.IdType; import lombok.Data;  /**  * 账号表  */ @Data @MpTable(value = \"operators\", comment = \"账号表\", indexes = {@MpIndex(name = \"idx_eid\", columns = {\"eid\"})}, uniqueIndexes = {@MpIndex(name = \"idx_passportuid\", columns = {\"passport_uid\"})}) public class Operators {      /** 账号id", nullable = true, example = "3")
		public Long operator_id;

		@Schema(description = "手机号", nullable = true, example = "13800138000")
		public String mobile;

		@Schema(description = "员工账号名", nullable = true, example = "staff01")
		public String login_name;

		@Schema(description = "操作员类型类型。admin:超级管理员;staff:员工;distributor:店铺管理员;dealer:经销商;merchant:商户;supplier:供应商;self_delivery_staff:自配送员", nullable = true, example = "staff")
		public String operator_type;

		@Schema(description = "公司id", nullable = true, example = "1")
		public Long company_id;

		@Schema(description = "是否禁用。1:是 0:否", nullable = true, example = "0")
		public Boolean is_disable;

		@Schema(description = "商户id", nullable = true, example = "0")
		public Long merchant_id;

		@Schema(description = "分销商 id 集合（**JSON 文本解码为对象数组**，元素含 distributor_id 等键；空/失败 []）", nullable = true, example = "[{\"distributor_id\":5}]")
		public Object distributor_ids;

		@Schema(description = "门店 id 集合（JSON 文本解码为数组/对象；空/失败 []）", nullable = true, example = "[1,2]")
		public Object shop_ids;

		@Schema(description = "名称", nullable = true, example = "张三")
		public String username;

		@Schema(description = "头像", nullable = true, example = "https://cdn.example.com/images/avatar.jpg")
		public String head_portrait;

		@Schema(description = "区域id", nullable = true, example = "0")
		public Long regionauth_id;

		@Schema(description = "联系人姓名", nullable = true, example = "张三")
		public String contact;

		@Schema(description = "分账信息（库 JSON 文本原样字符串）", nullable = true, example = "")
		public String split_ledger_info;

		@Schema(description = "adapay子商户开户时间", nullable = true, example = "0")
		public String adapay_open_account_time;

		@Schema(description = "经销商子账号父级id", nullable = true, example = "0")
		public String dealer_parent_id;

		@Schema(description = "是否是经销商主账号。1:是,0:否", nullable = true, example = "0")
		public Boolean is_dealer_main;

		@Schema(description = "是否是商户端超级管理员。1:是,0:否", nullable = true, example = "0")
		public Boolean is_merchant_main;

		@Schema(description = "是否是店铺超级管理员.1:是,0:否", nullable = true, example = "0")
		public Boolean is_distributor_main;

		@Schema(description = "passport_uid", nullable = true, example = "")
		public String passport_uid;

		@Schema(description = "可选绑定 Shopex 登录账号", nullable = true, example = "")
		public String shopex_bind_account;

		@Schema(description = "eid", nullable = true, example = "")
		public String eid;

		@Schema(description = "created", nullable = true, example = "1700000000")
		public Integer created;

		@Schema(description = "updated", nullable = true, example = "1700086400")
		public Integer updated;

		@ArraySchema(
				schema = @Schema(implementation = CompanysDataPassStoreRowDoc.class),
				arraySchema = @Schema(description = "关联门店行（按 distributor_ids 查店 created 倒序；caller=admin 且无 id 时取本公司前 100 店；含 distributor_id=0 或 caller=admin 时首插平台自营占位行（见 CompanysDataPassSelfRow））"))
		public List<CompanysDataPassStoreRowDoc> distributors;

		@Schema(description = "企业微信成员 userid（distributor_work_wechat_rel 首行 trim；无绑定/无效 operator 空串）", nullable = true, example = "")
		public String work_userid;

		@ArraySchema(
				schema = @Schema(implementation = CompanysDataPassRoleRowDoc.class),
				arraySchema = @Schema(description = "员工角色行（employee_rel_roles + roles；账号查无/operator 无效为 []）"))
		public List<CompanysDataPassRoleRowDoc> role_data;

	}


	/** 证据：{@code DistributorRowMaps.toApiRow}（73 键）+ formatStoreRow 派生（store_address/store_name/phone/rate 字符串化/布尔归一/distance_*）+ selfDeliveryRule + is_center=false。 */
	@Schema(name = "CompanysDataPassStoreRow", description = "关联门店行（80 键；平台自营占位行为 77 键变体，见 CompanysDataPassSelfRow）")
	public static class CompanysDataPassStoreRowDoc {

		@Schema(description = "distributor_id", nullable = true, example = "5")
		public Long distributor_id;

		@Schema(description = "门店id", nullable = true, example = "0")
		public Long shop_id;

		@Schema(description = "* Copyright 2019-2026 ShopeX  *  * Licensed under the Apache License, Version 2.0 (the \"License\");  * you may not use this file except in compliance with the License.  * You may obtain a copy of the License at  *  *     http://www.apache.org/licenses/LICENSE-2.0  *  * Unless required by applicable law or agreed to in writing, software  * distributed under the License is distributed on an \"AS IS\" BASIS,  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.  * See the License for the specific language governing permissions and  * limitations under the License.  */  package cn.shopex.ecshopx.distribution.domain;  import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex; import cn.shopex.ecshopx.common.mybatis.metadata.MpId; import cn.shopex.ecshopx.common.mybatis.metadata.MpField; import cn.shopex.ecshopx.common.mybatis.metadata.MpTable; import com.baomidou.mybatisplus.annotation.IdType; import java.math.BigDecimal; import lombok.Data;  /** 店铺表 */ @Data @MpTable(value = \"distribution_distributor\", comment = \"店铺表\", indexes = {@MpIndex(name = \"ix_is_distributor\", columns = {\"is_distributor\"}), @MpIndex(name = \"ix_shop_id\", columns = {\"shop_id\"}), @MpIndex(name = \"ix_company_id_shop_code\", columns = {\"company_id\", \"shop_code\"}), @MpIndex(name = \"ix_is_ziti\", columns = {\"is_ziti\"}), @MpIndex(name = \"idx_merchant_id\", columns = {\"merchant_id\"})}) public class Distributor {      @MpId(value = \"distributor_id\", type = IdType.AUTO, columnType = \"bigint\")     private Long distributorId;      /** 是否是主店铺（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_distributor;

		@Schema(description = "公司id", nullable = true, example = "1")
		public Long company_id;

		@Schema(description = "店铺手机号", nullable = true, example = "13800138000")
		public String mobile;

		@Schema(description = "店铺地址", nullable = true, example = "某某路 100 号")
		public String address;

		@Schema(description = "详细地址，门牌号", nullable = true, example = "2 栋 101")
		public String house_number;

		@Schema(description = "店铺名称", nullable = true, example = "示例门店")
		public String name;

		@Schema(description = "店铺名称首字母", nullable = true, example = "S")
		public String first_letter;

		@Schema(description = "自动同步总部商品（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean auto_sync_goods;

		@Schema(description = "店铺logo", nullable = true, example = "https://cdn.example.com/images/shop-logo.png")
		public String logo;

		@Schema(description = "其他联系方式", nullable = true, example = "021-00000000")
		public String contract_phone;

		@Schema(description = "店铺banner", nullable = true, example = "https://cdn.example.com/images/shop-banner.png")
		public String banner;

		@Schema(description = "联系人名称", nullable = true, example = "张三")
		public String contact;

		@Schema(description = "店铺是否有效", nullable = true, example = "")
		public String is_valid;

		@Schema(description = "腾讯地图纬度", nullable = true, example = "121.473701")
		public String lng;

		@Schema(description = "腾讯地图经度", nullable = true, example = "31.230416")
		public String lat;

		@Schema(description = "child_count", nullable = true, example = "0")
		public Integer child_count;

		@Schema(description = "门店id（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_default;

		@Schema(description = "是否审核店铺商品（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_audit_goods;

		@Schema(description = "是否支持自提（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_ziti;

		@Schema(description = "是否开启云仓可购买（店务立即购买等）（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_platform_store_buy;

		@Schema(description = "国家行政区划编码组合，逗号隔开（JSON/逗号串解码为数组；空 null；失败原串）", nullable = true, example = "[\"310000\",\"310100\",\"310115\"]")
		public Object regions_id;

		@Schema(description = "地区名称组合。json格式（JSON/逗号串解码为数组；空 null；失败原串）", nullable = true, example = "[\"上海市\",\"上海市\",\"浦东新区\"]")
		public Object regions;

		@Schema(description = "是否是中国国内门店 1:国内(包含港澳台),2:非国内", nullable = true, example = "0")
		public Integer is_domestic;

		@Schema(description = "是否为直营店 1:直营店,2:非直营店", nullable = true, example = "0")
		public Integer is_direct_store;

		@Schema(description = "province", nullable = true, example = "上海市")
		public String province;

		@Schema(description = "是否支持配送（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_delivery;

		@Schema(description = "city", nullable = true, example = "上海市")
		public String city;

		@Schema(description = "area", nullable = true, example = "浦东新区")
		public String area;

		@Schema(description = "营业时间", nullable = true, example = "09:00-21:00")
		public String hour;

		@Schema(description = "created", nullable = true, example = "1700000000")
		public Long created;

		@Schema(description = "updated", nullable = true, example = "1700086400")
		public Long updated;

		@Schema(description = "店铺号", nullable = true, example = "SH001")
		public String shop_code;

		@Schema(description = "企业微信的部门ID", nullable = true, example = "1")
		public Integer wechat_work_department_id;

		@Schema(description = "是否是总店配置", nullable = true, example = "0")
		public Integer distributor_self;

		@Schema(description = "区域id", nullable = true, example = "0")
		public Long regionauth_id;

		@Schema(description = "是否开启分账", nullable = true, example = "")
		public String is_open;

		@Schema(description = "分佣比例（库值/100 保留 2 位小数字符串；0/非法为空串）", nullable = true, example = "8.5")
		public String rate;

		@Schema(description = "是否开启同城配（不仅限于达达）,0:未开启,1:已开启（归一为 0/1）", nullable = true, example = "0")
		public Integer is_dada;

		@Schema(description = "* 业务类型(食品小吃-1,饮料-2,鲜花绿植-3,文印票务-8,便利店-9,水果生鲜-13,同城电商-19,      * 医药-20,蛋糕-21,酒品-24,小商品市场-25,服装-26,汽修零配-27,数码家电-28,小龙虾-29,个人-50,火锅-51,      * 个护美妆-53、母婴-55,家居家纺-57,手机-59,家装-61,其他-5)", nullable = true, example = "0")
		public Integer business;

		@Schema(description = "该门店在达达是否已创建,0:未创建,1:已创建（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean dada_shop_create;

		@Schema(description = "该门店在闪送是否已创建,0:未创建,1:已创建", nullable = true, example = "false")
		public Boolean shansong_shop_create;

		@Schema(description = "闪送店铺ID", nullable = true, example = "0")
		public Long shansong_store_id;

		@Schema(description = "店铺介绍", nullable = true, example = "门店简介")
		public String introduce;

		@Schema(description = "商户id", nullable = true, example = "0")
		public Long merchant_id;

		@Schema(description = "商户名（非库列，null 归空串）", nullable = true, example = "")
		public String merchant_name;

		@Schema(description = "店铺类型:0:自营,1:加盟", nullable = true, example = "0")
		public Integer distribution_type;

		@Schema(description = "下单是否需要选择街道社区（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_require_subdistrict;

		@Schema(description = "下单是否需要填写楼栋门牌号（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_require_building;

		@Schema(description = "配送距离", nullable = true, example = "5")
		public Integer delivery_distance;

		@Schema(description = "本店订单到店售后", nullable = true, example = "0")
		public Integer offline_aftersales;

		@Schema(description = "退货到本店退货点", nullable = true, example = "0")
		public Integer offline_aftersales_self;

		@Schema(description = "本店订单到其他店铺售后", nullable = true, example = "")
		public String offline_aftersales_distributor_id;

		@Schema(description = "其他店铺订单到本店售后", nullable = true, example = "0")
		public Integer offline_aftersales_other;

		@Schema(description = "是否支持自配送（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_self_delivery;

		@Schema(description = "自配送预计需要的时间（小时）", nullable = true, example = "0")
		public Integer freight_time;

		@Schema(description = "退款退货可退运费 1是 0否", nullable = true, example = "0")
		public Integer is_refund_freight;

		@Schema(description = "旺店通门店编号", nullable = true, example = "")
		public String wdt_shop_no;

		@Schema(description = "旺店通门店ID", nullable = true, example = "0")
		public Long wdt_shop_id;

		@Schema(description = "聚水潭店铺编号", nullable = true, example = "0")
		public Long jst_shop_id;

		@Schema(description = "kuaizhen580门店ID", nullable = true, example = "0")
		public Long kuaizhen_store_id;

		@Schema(description = "是否开启店铺隔离", nullable = true, example = "0")
		public Long open_divided;

		@Schema(description = "收款主体，0=平台，1=店铺", nullable = true, example = "0")
		public Integer payment_subject;

		@Schema(description = "店铺分类id", nullable = true, example = "0")
		public Long distributor_category_id;

		@Schema(description = "入驻审核状态，0未审核，1已审核（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean review_status;

		@Schema(description = "经销商ID", nullable = true, example = "0")
		public Integer dealer_id;

		@Schema(description = "分账信息", nullable = true, example = "")
		public String split_ledger_info;

		@Schema(description = "斗拱分账信息", nullable = true, example = "")
		public String bspay_split_ledger_info;

		@Schema(description = "店铺来源，1管理端添加，2小程序申请入驻，3外部开放接口添加", nullable = true, example = "0")
		public Integer source_from;

		@Schema(description = "是否开启业务员（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_open_salesman;

		@Schema(description = "是否展示导购 0:不展示 1:展示固定URL 2:展示归属导购", nullable = true, example = "0")
		public Integer show_salesperson;

		@Schema(description = "导购固定码URL", nullable = true, example = "")
		public String fixed_salesperson_qrcode_url;

		@Schema(description = "store_address", nullable = true, example = "上海市浦东新区某某路 100 号")
		public String store_address;

		@Schema(description = "store_name", nullable = true, example = "示例门店")
		public String store_name;

		@Schema(description = "phone", nullable = true, example = "13800138000")
		public String phone;

		@Schema(description = "distance_show", nullable = true, example = "")
		public String distance_show;

		@Schema(description = "distance_unit", nullable = true, example = "")
		public String distance_unit;

		@Schema(description = "自配送配置（Redis SelfDeliverySetting:{sha1(companyId)}:{店 id，总部 0}；缺省模板）")
		public CompanysDataPassSelfDeliveryRuleDoc selfDeliveryRule;

		@Schema(description = "是否平台总部占位行（普通门店行恒 false）", example = "false")
		public Boolean is_center;

	}


	/** 证据：{@code DistributorSelfMetaService.getDistributorSelfSimpleInfo}：占位默认（distributor_id=0、name/store_name=平台自营）+ 自营店 formatStoreInfoOnly 覆盖 10 展示键；regions_id/regions/is_dada/dada_shop_create/shansong_shop_create 置 null；剔除 source_from/merchant_name/selfDeliveryRule；is_center=true。 */
	@Schema(name = "CompanysDataPassSelfRow", description = "平台自营占位行（77 键；distributors 首元素变体）")
	public static class CompanysDataPassSelfRowDoc {

		@Schema(description = "恒 0（平台总部占位）", nullable = true, example = "0")
		public Long distributor_id;

		@Schema(description = "门店id", nullable = true, example = "0")
		public Long shop_id;

		@Schema(description = "* Copyright 2019-2026 ShopeX  *  * Licensed under the Apache License, Version 2.0 (the \"License\");  * you may not use this file except in compliance with the License.  * You may obtain a copy of the License at  *  *     http://www.apache.org/licenses/LICENSE-2.0  *  * Unless required by applicable law or agreed to in writing, software  * distributed under the License is distributed on an \"AS IS\" BASIS,  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.  * See the License for the specific language governing permissions and  * limitations under the License.  */  package cn.shopex.ecshopx.distribution.domain;  import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex; import cn.shopex.ecshopx.common.mybatis.metadata.MpId; import cn.shopex.ecshopx.common.mybatis.metadata.MpField; import cn.shopex.ecshopx.common.mybatis.metadata.MpTable; import com.baomidou.mybatisplus.annotation.IdType; import java.math.BigDecimal; import lombok.Data;  /** 店铺表 */ @Data @MpTable(value = \"distribution_distributor\", comment = \"店铺表\", indexes = {@MpIndex(name = \"ix_is_distributor\", columns = {\"is_distributor\"}), @MpIndex(name = \"ix_shop_id\", columns = {\"shop_id\"}), @MpIndex(name = \"ix_company_id_shop_code\", columns = {\"company_id\", \"shop_code\"}), @MpIndex(name = \"ix_is_ziti\", columns = {\"is_ziti\"}), @MpIndex(name = \"idx_merchant_id\", columns = {\"merchant_id\"})}) public class Distributor {      @MpId(value = \"distributor_id\", type = IdType.AUTO, columnType = \"bigint\")     private Long distributorId;      /** 是否是主店铺（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_distributor;

		@Schema(description = "公司id", nullable = true, example = "1")
		public Long company_id;

		@Schema(description = "店铺手机号", nullable = true, example = "13800138000")
		public String mobile;

		@Schema(description = "店铺地址", nullable = true, example = "某某路 100 号")
		public String address;

		@Schema(description = "详细地址，门牌号", nullable = true, example = "2 栋 101")
		public String house_number;

		@Schema(description = "门店名（缺省「平台自营」；有自营店时覆盖为其 name）", nullable = true, example = "平台自营")
		public String name;

		@Schema(description = "店铺名称首字母", nullable = true, example = "S")
		public String first_letter;

		@Schema(description = "自动同步总部商品（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean auto_sync_goods;

		@Schema(description = "店铺logo", nullable = true, example = "https://cdn.example.com/images/shop-logo.png")
		public String logo;

		@Schema(description = "其他联系方式", nullable = true, example = "021-00000000")
		public String contract_phone;

		@Schema(description = "店铺banner", nullable = true, example = "https://cdn.example.com/images/shop-banner.png")
		public String banner;

		@Schema(description = "联系人名称", nullable = true, example = "张三")
		public String contact;

		@Schema(description = "店铺是否有效", nullable = true, example = "")
		public String is_valid;

		@Schema(description = "腾讯地图纬度", nullable = true, example = "121.473701")
		public String lng;

		@Schema(description = "腾讯地图经度", nullable = true, example = "31.230416")
		public String lat;

		@Schema(description = "child_count", nullable = true, example = "0")
		public Integer child_count;

		@Schema(description = "门店id（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_default;

		@Schema(description = "是否审核店铺商品（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_audit_goods;

		@Schema(description = "是否支持自提（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_ziti;

		@Schema(description = "是否开启云仓可购买（店务立即购买等）（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_platform_store_buy;

		@Schema(description = "恒 null（占位行置空）", nullable = true)
		public Object regions_id;

		@Schema(description = "恒 null（占位行置空）", nullable = true)
		public Object regions;

		@Schema(description = "是否是中国国内门店 1:国内(包含港澳台),2:非国内", nullable = true, example = "0")
		public Integer is_domestic;

		@Schema(description = "是否为直营店 1:直营店,2:非直营店", nullable = true, example = "0")
		public Integer is_direct_store;

		@Schema(description = "province", nullable = true, example = "上海市")
		public String province;

		@Schema(description = "是否支持配送（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_delivery;

		@Schema(description = "city", nullable = true, example = "上海市")
		public String city;

		@Schema(description = "area", nullable = true, example = "浦东新区")
		public String area;

		@Schema(description = "营业时间", nullable = true, example = "09:00-21:00")
		public String hour;

		@Schema(description = "created", nullable = true, example = "1700000000")
		public Long created;

		@Schema(description = "updated", nullable = true, example = "1700086400")
		public Long updated;

		@Schema(description = "店铺号", nullable = true, example = "SH001")
		public String shop_code;

		@Schema(description = "企业微信的部门ID", nullable = true, example = "1")
		public Integer wechat_work_department_id;

		@Schema(description = "是否是总店配置", nullable = true, example = "0")
		public Integer distributor_self;

		@Schema(description = "区域id", nullable = true, example = "0")
		public Long regionauth_id;

		@Schema(description = "是否开启分账", nullable = true, example = "")
		public String is_open;

		@Schema(description = "分佣比例（库值/100 保留 2 位小数字符串；0/非法为空串）", nullable = true, example = "8.5")
		public String rate;

		@Schema(description = "恒 null（占位行置空）", nullable = true)
		public Object is_dada;

		@Schema(description = "* 业务类型(食品小吃-1,饮料-2,鲜花绿植-3,文印票务-8,便利店-9,水果生鲜-13,同城电商-19,      * 医药-20,蛋糕-21,酒品-24,小商品市场-25,服装-26,汽修零配-27,数码家电-28,小龙虾-29,个人-50,火锅-51,      * 个护美妆-53、母婴-55,家居家纺-57,手机-59,家装-61,其他-5)", nullable = true, example = "0")
		public Integer business;

		@Schema(description = "恒 null（占位行置空）", nullable = true)
		public Object dada_shop_create;

		@Schema(description = "恒 null（占位行置空）", nullable = true)
		public Object shansong_shop_create;

		@Schema(description = "闪送店铺ID", nullable = true, example = "0")
		public Long shansong_store_id;

		@Schema(description = "店铺介绍", nullable = true, example = "门店简介")
		public String introduce;

		@Schema(description = "商户id", nullable = true, example = "0")
		public Long merchant_id;

		@Schema(description = "店铺类型:0:自营,1:加盟", nullable = true, example = "0")
		public Integer distribution_type;

		@Schema(description = "下单是否需要选择街道社区（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_require_subdistrict;

		@Schema(description = "下单是否需要填写楼栋门牌号（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_require_building;

		@Schema(description = "配送距离", nullable = true, example = "5")
		public Integer delivery_distance;

		@Schema(description = "本店订单到店售后", nullable = true, example = "0")
		public Integer offline_aftersales;

		@Schema(description = "退货到本店退货点", nullable = true, example = "0")
		public Integer offline_aftersales_self;

		@Schema(description = "本店订单到其他店铺售后", nullable = true, example = "")
		public String offline_aftersales_distributor_id;

		@Schema(description = "其他店铺订单到本店售后", nullable = true, example = "0")
		public Integer offline_aftersales_other;

		@Schema(description = "是否支持自配送（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_self_delivery;

		@Schema(description = "自配送预计需要的时间（小时）", nullable = true, example = "0")
		public Integer freight_time;

		@Schema(description = "退款退货可退运费 1是 0否", nullable = true, example = "0")
		public Integer is_refund_freight;

		@Schema(description = "旺店通门店编号", nullable = true, example = "")
		public String wdt_shop_no;

		@Schema(description = "旺店通门店ID", nullable = true, example = "0")
		public Long wdt_shop_id;

		@Schema(description = "聚水潭店铺编号", nullable = true, example = "0")
		public Long jst_shop_id;

		@Schema(description = "kuaizhen580门店ID", nullable = true, example = "0")
		public Long kuaizhen_store_id;

		@Schema(description = "是否开启店铺隔离", nullable = true, example = "0")
		public Long open_divided;

		@Schema(description = "收款主体，0=平台，1=店铺", nullable = true, example = "0")
		public Integer payment_subject;

		@Schema(description = "店铺分类id", nullable = true, example = "0")
		public Long distributor_category_id;

		@Schema(description = "入驻审核状态，0未审核，1已审核（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean review_status;

		@Schema(description = "经销商ID", nullable = true, example = "0")
		public Integer dealer_id;

		@Schema(description = "分账信息", nullable = true, example = "")
		public String split_ledger_info;

		@Schema(description = "斗拱分账信息", nullable = true, example = "")
		public String bspay_split_ledger_info;

		@Schema(description = "是否开启业务员（数值 1/true 归一为布尔）", nullable = true, example = "false")
		public Boolean is_open_salesman;

		@Schema(description = "是否展示导购 0:不展示 1:展示固定URL 2:展示归属导购", nullable = true, example = "0")
		public Integer show_salesperson;

		@Schema(description = "导购固定码URL", nullable = true, example = "")
		public String fixed_salesperson_qrcode_url;

		@Schema(description = "store_address", nullable = true, example = "上海市浦东新区某某路 100 号")
		public String store_address;

		@Schema(description = "门店展示名（缺省「平台自营」；有自营店时覆盖）", nullable = true, example = "平台自营")
		public String store_name;

		@Schema(description = "phone", nullable = true, example = "13800138000")
		public String phone;

		@Schema(description = "distance_show", nullable = true, example = "")
		public String distance_show;

		@Schema(description = "distance_unit", nullable = true, example = "")
		public String distance_unit;

		@Schema(description = "恒 true（平台总部占位标记）", nullable = true, example = "true")
		public Boolean is_center;

	}


	/** 证据：{@code OperatorDeliveryStaffRoleDataService.roleToRow}（8 键；permission JSON 解码失败 null）。 */
	@Schema(name = "CompanysDataPassRoleRow", description = "员工角色行（8 键）")
	public static class CompanysDataPassRoleRowDoc {

		@Schema(description = "角色 id", nullable = true, example = "2")
		public Long role_id;

		@Schema(description = "公司 id", nullable = true, example = "1")
		public Long company_id;

		@Schema(description = "所属门店 id", nullable = true, example = "5")
		public Long distributor_id;

		@Schema(description = "角色名", nullable = true, example = "客服")
		public String role_name;

		@Schema(description = "角色来源", nullable = true, example = "custom")
		public String role_source;

		@Schema(description = "权限载荷（库 JSON 解码为对象；空/失败 null）", nullable = true, example = "{\"order\":[\"view\"]}")
		public Object permission;

		@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700086400")
		public Integer updated;

	}


	/** 证据：{@code SelfDeliverySettingReadService.getSetting/defaultTemplate}（Redis 命中透传，缺省 4 键模板）。 */
	@Schema(name = "CompanysDataPassSelfDeliveryRule", description = "自配送配置（4 键）")
	public static class CompanysDataPassSelfDeliveryRuleDoc {

		@Schema(description = "是否开启自配送", example = "false")
		public Boolean is_open;

		@Schema(description = "起送金额", example = "0")
		public Integer min_amount;

		@Schema(description = "基础配送费", example = "0")
		public Integer freight_fee;

		@ArraySchema(
				schema = @Schema(implementation = CompanysDataPassSelfDeliveryRuleItemDoc.class),
				arraySchema = @Schema(description = "满减规则（缺省 2 条空规则）"))
		public List<CompanysDataPassSelfDeliveryRuleItemDoc> rule;
	}

	@Schema(name = "CompanysDataPassSelfDeliveryRuleItem", description = "自配送满减规则（3 键）")
	public static class CompanysDataPassSelfDeliveryRuleItemDoc {

		@Schema(description = "是否启用该档", example = "false")
		public Boolean selected;

		@Schema(description = "满额门槛", example = "0")
		public Integer full;

		@Schema(description = "该档配送费", example = "0")
		public Integer freight_fee;
	}
}
